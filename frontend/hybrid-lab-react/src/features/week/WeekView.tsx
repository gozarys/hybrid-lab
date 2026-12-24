import { DAY_INITIALS, DAY_LABELS, WEEK_DAYS } from '../../data/week'
import { ZONES } from '../../data/zones'
import { SIMULATED_DATE } from '../../data/demo'
import type { DayId, TrainingSession, Zone } from '../../domain/types'
import { ZoneLoadPanel } from '../charge/ZoneLoadPanel'

const ZONE_SHORT_LABELS: Record<Zone, string> = {
  'Haut du corps': 'Haut',
  'Bas du corps': 'Bas',
  'Core/HIIT': 'Core / HIIT',
  Endurance: 'Endurance',
}

function getRpeTone(rpe: number): string {
  if (rpe <= 3) return 'rpe-easy'
  if (rpe <= 6) return 'rpe-moderate'
  return 'rpe-hard'
}

function getZoneRpe(session: TrainingSession, zone: Zone): number {
  return session.zoneRpe?.[zone] ?? session.plannedRpe
}

function WeekMatrix({ sessions }: { sessions: TrainingSession[] }) {
  return (
    <section className="week-matrix" aria-label="Matrice hebdomadaire zone par jour">
      <div className="matrix-grid">
        {WEEK_DAYS.map((day: DayId, dayIndex) => (
          <div
            className={`matrix-day-heading ${day === SIMULATED_DATE ? 'current' : ''}`}
            key={day}
            style={{ gridColumn: dayIndex + 2, gridRow: 1 }}
            aria-label={`${DAY_LABELS[day].short} ${DAY_LABELS[day].date}${day === SIMULATED_DATE ? ', aujourd’hui' : ''}`}
          >
            {DAY_INITIALS[day]}
          </div>
        ))}

        {ZONES.map((zone, zoneIndex) => (
          <div
            className="matrix-zone-label"
            key={zone}
            style={{ gridColumn: 1, gridRow: zoneIndex + 2 }}
          >
            {ZONE_SHORT_LABELS[zone]}
          </div>
        ))}

        {WEEK_DAYS.map((day, dayIndex) => (
          <div
            className={`matrix-day-track ${day === SIMULATED_DATE ? 'current' : ''}`}
            key={`track-${day}`}
            style={{ gridColumn: dayIndex + 2, gridRow: '2 / 6' }}
            aria-hidden="true"
          />
        ))}

        {sessions.map((session) => {
          const zoneIndexes = session.zones.map((zone) => ZONES.indexOf(zone))
          const firstIndex = Math.min(...zoneIndexes)
          const lastIndex = Math.max(...zoneIndexes)
          const dayIndex = WEEK_DAYS.indexOf(session.day)

          if (session.zones.length > 1) {
            const firstZone = ZONES[firstIndex]
            const lastZone = ZONES[lastIndex]
            return (
              <button
                type="button"
                className={`matrix-session matrix-multi-zone ${getRpeTone(session.plannedRpe)}`}
                key={session.id}
                style={{ gridColumn: dayIndex + 2, gridRow: `${firstIndex + 2} / ${lastIndex + 3}` }}
                aria-label={`${session.name}, ${session.zones.map((zone) => `${zone} RPE ${getZoneRpe(session, zone)}`).join(', ')}`}
              >
                <strong className={getRpeTone(getZoneRpe(session, firstZone))}>
                  {getZoneRpe(session, firstZone)}
                </strong>
                <span>{session.name.replace(' double', '')}</span>
                <strong className={getRpeTone(getZoneRpe(session, lastZone))}>
                  {getZoneRpe(session, lastZone)}
                </strong>
              </button>
            )
          }

          const zone = session.zones[0]
          return (
            <div
              className={`matrix-session ${getRpeTone(session.plannedRpe)}`}
              key={session.id}
              style={{ gridColumn: dayIndex + 2, gridRow: firstIndex + 2 }}
              aria-label={`${ZONE_SHORT_LABELS[zone]}, ${DAY_LABELS[session.day].short}: RPE ${session.plannedRpe}`}
            >
              {session.plannedRpe}
            </div>
          )
        })}
      </div>

      <div className="matrix-legend" aria-label="Légende des niveaux RPE">
        <span><i className="rpe-easy" /> RPE 1–3</span>
        <span><i className="rpe-moderate" /> 4–6</span>
        <span><i className="rpe-hard" /> 7–10</span>
        <span>Vide = repos</span>
      </div>
    </section>
  )
}

export function WeekView({ sessions }: { sessions: TrainingSession[] }) {
  return (
    <div className="mobile-view week-view">
      <header className="mobile-header simple">
        <div>
          <span>SEMAINE 52 · 21–27 DÉC.</span>
          <h1>Ma semaine</h1>
        </div>
      </header>
      <WeekMatrix sessions={sessions} />
      <ZoneLoadPanel />
    </div>
  )
}
