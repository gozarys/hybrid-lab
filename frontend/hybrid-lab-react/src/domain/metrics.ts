import type { DayId, TrainingMetrics, TrainingSession } from './types'

export const WEEK_DAYS: DayId[] = [
  '2026-12-21',
  '2026-12-22',
  '2026-12-23',
  '2026-12-24',
  '2026-12-25',
  '2026-12-26',
  '2026-12-27',
]

export function sessionLoad(session: TrainingSession): number {
  return session.durationMinutes * session.plannedRpe
}

export function weeklyLoad(sessions: TrainingSession[]): number {
  return sessions.reduce((total, session) => total + sessionLoad(session), 0)
}

export function averageRpe(sessions: TrainingSession[]): number {
  const duration = sessions.reduce((total, session) => total + session.durationMinutes, 0)
  if (duration === 0) return 0
  return weeklyLoad(sessions) / duration
}

export function dailyLoads(sessions: TrainingSession[]): Record<DayId, number> {
  const result = Object.fromEntries(WEEK_DAYS.map((day) => [day, 0])) as Record<DayId, number>
  sessions.forEach((session) => {
    result[session.day] += sessionLoad(session)
  })
  return result
}

export function sampleStandardDeviation(values: number[]): number {
  if (values.length < 2) return 0
  const mean = values.reduce((total, value) => total + value, 0) / values.length
  const variance = values.reduce((total, value) => total + (value - mean) ** 2, 0) / (values.length - 1)
  return Math.sqrt(variance)
}

export function monotonicity(sessions: TrainingSession[]): number {
  const loads = WEEK_DAYS.map((day) => dailyLoads(sessions)[day])
  const mean = loads.reduce((total, value) => total + value, 0) / loads.length
  const deviation = sampleStandardDeviation(loads)
  if (deviation === 0) return 0
  return mean / deviation
}

export function getTrainingMetrics(sessions: TrainingSession[]): TrainingMetrics {
  const loads = dailyLoads(sessions)
  const ratio = monotonicity(sessions)
  const load = weeklyLoad(sessions)
  return {
    sessionCount: sessions.length,
    durationMinutes: sessions.reduce((total, session) => total + session.durationMinutes, 0),
    loadUa: load,
    averageRpe: averageRpe(sessions),
    monotonicity: ratio,
    constraint: load * ratio,
    dailyLoads: loads,
  }
}
