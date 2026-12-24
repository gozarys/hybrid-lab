import { useState } from 'react'
import { Plus } from 'lucide-react'
import { RpeBadge } from '../../components/sessions/RpeBadge'
import { SIMULATED_DATE } from '../../data/demo'
import { DAY_LABELS, WEEK_DAYS } from '../../data/week'
import { ZONES, ZONE_LOADS } from '../../data/zones'
import { getTrainingMetrics } from '../../domain/metrics'
import type { AdaptationProposal, TrainingSession, Zone } from '../../domain/types'
import { formatDuration } from '../../utils/format'
import { ProposalPanel } from '../adaptation/ProposalPanel'

const ZONE_DESCRIPTIONS: Record<Zone, string> = {
  'Haut du corps': 'Dos, épaules, grip',
  'Bas du corps': 'Quadris, ischios, mollets',
  'Core/HIIT': 'Posture, métabolique',
  Endurance: 'Zones 1 et 2',
}

function ZoneGauge({ zone, value }: { zone: Zone; value: number }) {
  return (
    <div className="desktop-zone-gauge">
      <div>
        <span>{zone}</span>
        <strong>{value} %</strong>
      </div>
      <div className="desktop-gauge-track" aria-label={`${zone}: ${value} pour cent`}>
        <span className={value > 60 ? 'high' : ''} style={{ width: `${value}%` }} />
        <i />
      </div>
    </div>
  )
}

export function DesktopView({
  sessions,
  proposal,
  proposalOpen,
  setProposalOpen,
  onProposalDecision,
}: {
  sessions: TrainingSession[]
  proposal: AdaptationProposal | undefined
  proposalOpen: boolean
  setProposalOpen: (open: boolean) => void
  onProposalDecision: (accepted: boolean) => void
}) {
  const [selectedSessionId, setSelectedSessionId] = useState(
    sessions.find((session) => session.id === 'mer-renforcement')?.id ?? sessions[0]?.id,
  )
  const metrics = getTrainingMetrics(sessions)
  const selectedSession =
    sessions.find((session) => session.id === selectedSessionId) ?? sessions[0]

  const positionedSessions = sessions.map((session) => {
    const zoneIndexes = session.zones.map((zone) => ZONES.indexOf(zone))
    const firstZone = Math.min(...zoneIndexes)
    const lastZone = Math.max(...zoneIndexes)
    const dayIndex = WEEK_DAYS.indexOf(session.day)

    return {
      session,
      gridColumn: dayIndex + 2,
      gridRow: `${firstZone + 2} / ${lastZone + 3}`,
    }
  })

  return (
    <main className="desktop-app">
      <header className="desktop-header">
        <div className="desktop-title">
          <span>hybrid-lab · SEMAINE 52</span>
          <h1>21 – 27 décembre</h1>
        </div>
        <div className="desktop-metrics">
          <div>
            <span>Charge s-RPE</span>
            <strong>{metrics.loadUa.toLocaleString('fr-FR')} / 2 500</strong>
          </div>
          <div>
            <span>Durée totale</span>
            <strong>{formatDuration(metrics.durationMinutes)}</strong>
          </div>
          <div>
            <span>Séances</span>
            <strong>{metrics.sessionCount}</strong>
          </div>
          <div>
            <span>RPE moyen</span>
            <strong>{metrics.averageRpe.toFixed(1)} / 10</strong>
          </div>
        </div>
        <button type="button" className="desktop-add-button">
          <Plus size={16} />
          Ajouter une séance
        </button>
      </header>

      <div className="desktop-layout">
        <section className="desktop-board" aria-label="Planning hebdomadaire par zone">
          <div className="desktop-schedule-grid">
            {WEEK_DAYS.map((day, dayIndex) => (
              <div
                key={day}
                className={`desktop-day-heading ${day === SIMULATED_DATE ? 'current' : ''}`}
                style={{ gridColumn: dayIndex + 2, gridRow: 1 }}
              >
                <strong>{DAY_LABELS[day].short} {DAY_LABELS[day].date}</strong>
                {day === SIMULATED_DATE ? <span>Aujourd’hui</span> : null}
              </div>
            ))}

            {ZONES.map((zone, zoneIndex) => (
              <div
                className="desktop-zone-name"
                key={zone}
                style={{ gridColumn: 1, gridRow: zoneIndex + 2 }}
              >
                <strong>{zone}</strong>
                <span>{ZONE_DESCRIPTIONS[zone]}</span>
              </div>
            ))}

            {ZONES.flatMap((zone, zoneIndex) =>
              WEEK_DAYS.map((day, dayIndex) => (
                <div
                  className={`desktop-zone-background ${day === SIMULATED_DATE ? 'current' : ''}`}
                  key={`${zone}-${day}`}
                  style={{ gridColumn: dayIndex + 2, gridRow: zoneIndex + 2 }}
                  aria-hidden="true"
                />
              )),
            )}

            {positionedSessions.map(({ session, gridColumn, gridRow }) => {
              const zoneRpes = Object.values(session.zoneRpe ?? {})
              const minZoneRpe = zoneRpes.length ? Math.min(...zoneRpes) : undefined
              const maxZoneRpe = zoneRpes.length ? Math.max(...zoneRpes) : undefined
              const rpeText =
                minZoneRpe !== undefined && maxZoneRpe !== undefined
                  ? minZoneRpe === maxZoneRpe
                    ? `RPE ${minZoneRpe}`
                    : `RPE ${minZoneRpe}-${maxZoneRpe}`
                  : undefined

              return (
                <button
                  type="button"
                  className={`desktop-session-card ${selectedSessionId === session.id ? 'selected' : ''} ${session.zones.length > 1 ? 'multi-zone' : ''}`}
                  key={session.id}
                  style={{ gridColumn, gridRow }}
                  onClick={() => setSelectedSessionId(session.id)}
                  aria-label={`Sélectionner ${session.name}, ${session.zones.join(' et ')}, RPE ${session.plannedRpe}`}
                >
                  <strong>{session.name}</strong>
                  <span>{session.time ? `${session.time} · ` : ''}{formatDuration(session.durationMinutes)}</span>
                  <RpeBadge
                    rpe={maxZoneRpe ?? session.plannedRpe}
                    label={rpeText}
                  />
                  {session.note ? <small>{session.note}</small> : null}
                </button>
              )
            })}

            <strong className="desktop-total-label" style={{ gridColumn: 1, gridRow: 6 }}>
              Total / jour
            </strong>
            {WEEK_DAYS.map((day, dayIndex) => (
              <strong
                className="desktop-day-total"
                key={day}
                style={{ gridColumn: dayIndex + 2, gridRow: 6 }}
              >
                {formatDuration(
                  sessions
                    .filter((session) => session.day === day)
                    .reduce((total, session) => total + session.durationMinutes, 0),
                )}
              </strong>
            ))}
          </div>
        </section>

        <aside className="desktop-detail">
          {selectedSession ? (
            <section className="desktop-selected-session">
              <span className="desktop-eyebrow">Séance sélectionnée</span>
              <h2>{selectedSession.name}</h2>
              <p>
                {DAY_LABELS[selectedSession.day].short} {DAY_LABELS[selectedSession.day].date}
                {' · '}{selectedSession.time ? `${selectedSession.time} · ` : ''}
                {formatDuration(selectedSession.durationMinutes)}
              </p>
              <div className="desktop-selected-rpe">
                <RpeBadge rpe={selectedSession.plannedRpe} />
                <span>{selectedSession.zones.join(' · ')}</span>
              </div>
              {selectedSession.zoneRpe ? (
                <div className="zone-rpe-details">
                  {Object.entries(selectedSession.zoneRpe).map(([zone, rpe]) => (
                    <span key={zone}>{zone}: RPE {rpe}</span>
                  ))}
                </div>
              ) : null}
            </section>
          ) : null}

          {proposalOpen && proposal ? (
            <ProposalPanel
              proposal={proposal}
              onAccept={() => onProposalDecision(true)}
              onRefuse={() => onProposalDecision(false)}
            />
          ) : proposal ? (
            <section className="desktop-alert">
              <strong>Bas du corps surchargé</strong>
              <span>Remplacer le HIIT de vendredi par 30 min de mobilité.</span>
              <button type="button" onClick={() => setProposalOpen(true)}>
                Adapter ma semaine
              </button>
            </section>
          ) : null}

          <section className="desktop-zone-loads">
            <h2>Charge par zone</h2>
            {ZONES.map((zone) => (
              <ZoneGauge key={zone} zone={zone} value={ZONE_LOADS[zone]} />
            ))}
            <p className="desktop-gauge-note">Cadre = zone cible · Charge indicative par zone</p>
          </section>
        </aside>
      </div>
    </main>
  )
}
