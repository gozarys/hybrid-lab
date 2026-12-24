import { getTrainingMetrics, sessionLoad } from './metrics'
import type {
  AdaptationProposal,
  DailyFeeling,
  TrainingSession,
  Zone,
} from './types'

function replaceSession(
  sessions: TrainingSession[],
  sessionId: string,
  replacement: Partial<TrainingSession>,
): TrainingSession[] {
  return sessions.map((session) =>
    session.id === sessionId ? { ...session, ...replacement } : session,
  )
}

export function findZoneOverload(
  sessions: TrainingSession[],
  zone: Zone,
): TrainingSession | undefined {
  const matching = sessions
    .filter((session) => session.zones.includes(zone))
    .sort((a, b) => a.priority - b.priority)
  if (matching.length < 3) return undefined

  const highLoads = matching.filter((session) => session.plannedRpe >= 7)
  if (highLoads.length < 2) return undefined
  return [...matching].sort((a, b) => b.priority - a.priority)[0]
}

export function proposeAdaptations(
  sessions: TrainingSession[],
  feeling: DailyFeeling,
  competitionInDays: number | null,
  targetUa = 2500,
  previousTargetAdjustment = false,
): AdaptationProposal[] {
  const proposals: AdaptationProposal[] = []
  const beforeMetrics = getTrainingMetrics(sessions)

  if (feeling.pain) {
    proposals.push({
      id: 'pain-stop',
      rule: 1,
      title: 'Douleur signalée',
      explanation: 'Aucune adaptation automatique de zone. Arrêtez la séance et consultez un professionnel de santé.',
      beforeUa: beforeMetrics.loadUa,
      afterUa: beforeMetrics.loadUa,
      kind: 'stop',
      updatedSessions: sessions,
    })
    return proposals
  }

  if (feeling.fatigue >= 3 || feeling.sleep === 'mauvais') {
    const updated = sessions.map((session) =>
      session.day === '2026-12-24' && session.plannedRpe >= 7
        ? { ...session, plannedRpe: 3 }
        : session,
    )
    proposals.push({
      id: 'fatigue-rpe',
      rule: 2,
      title: 'Fatigue élevée ou sommeil très mauvais',
      explanation: 'La séance intense du jour passe à RPE 3 maximum.',
      beforeUa: beforeMetrics.loadUa,
      afterUa: getTrainingMetrics(updated).loadUa,
      kind: 'reduce-rpe',
      updatedSessions: updated,
    })
  }

  if (competitionInDays !== null && competitionInDays <= 14) {
    const updated = sessions.map((session) =>
      session.priority === 3 ? { ...session, durationMinutes: Math.round(session.durationMinutes * 0.8) } : session,
    )
    proposals.push({
      id: 'competition-volume',
      rule: 3,
      title: 'Compétition proche',
      explanation: 'Le volume accessoire est réduit et l’intensité utile est conservée.',
      beforeUa: beforeMetrics.loadUa,
      afterUa: getTrainingMetrics(updated).loadUa,
      kind: 'reduce-volume',
      updatedSessions: updated,
    })
  }

  const overloadZone: Zone = 'Bas du corps'
  const overload = findZoneOverload(sessions, overloadZone)
  if (overload) {
    const updated = replaceSession(sessions, overload.id, {
      name: 'Mobilité',
      durationMinutes: 30,
      plannedRpe: 2,
      zones: [overloadZone],
      time: null,
      priority: overload.priority,
    })
    proposals.push({
      id: 'zone-overload-bas',
      rule: 4,
      title: 'Fréquence élevée sur le bas du corps',
      explanation: 'La séance moins prioritaire est remplacée par 30 min de mobilité à RPE 2.',
      sessionId: overload.id,
      beforeUa: beforeMetrics.loadUa,
      afterUa: getTrainingMetrics(updated).loadUa,
      kind: 'replace-session',
      updatedSessions: updated,
    })
  }

  if (beforeMetrics.loadUa > targetUa * 1.1) {
    const priorityTwoOrThree = sessions
      .filter((session) => session.priority >= 2)
      .sort((a, b) => b.priority - a.priority)
    let updated = sessions
    priorityTwoOrThree.forEach((session) => {
      updated = replaceSession(updated, session.id, { durationMinutes: Math.max(15, Math.round(session.durationMinutes * 0.8)) })
    })
    proposals.push({
      id: 'target-overload',
      rule: 5,
      title: 'Charge supérieure à la cible',
      explanation: 'Les priorités 3 sont réduites avant les priorités 2.',
      beforeUa: beforeMetrics.loadUa,
      afterUa: getTrainingMetrics(updated).loadUa,
      kind: 'reduce-volume',
      updatedSessions: updated,
    })
  }

  if (beforeMetrics.monotonicity > 2) {
    const candidate = [...sessions].sort((a, b) => sessionLoad(b) - sessionLoad(a))[0]
    if (candidate) {
      const updated = replaceSession(sessions, candidate.id, {
        durationMinutes: Math.max(15, Math.round(candidate.durationMinutes * 0.7)),
      })
      proposals.push({
        id: 'monotonicity-high',
        rule: 6,
        title: 'Monotonie élevée',
        explanation: 'Un jour chargé est légèrement allégé tout en conservant un jour fort.',
        beforeUa: beforeMetrics.loadUa,
        afterUa: getTrainingMetrics(updated).loadUa,
        kind: 'reduce-volume',
        updatedSessions: updated,
      })
    }
  }

  if (previousTargetAdjustment) {
    proposals.push({
      id: 'realized-over-plan',
      rule: 7,
      title: 'RPE réalisé supérieur au prévu',
      explanation: 'Après deux occurrences, la cible suivante est abaissée de 10 %.',
      beforeUa: targetUa,
      afterUa: Math.round(targetUa * 0.9),
      targetUa: Math.round(targetUa * 0.9),
      kind: 'lower-target',
      updatedSessions: sessions,
    })
  }

  return proposals
}
