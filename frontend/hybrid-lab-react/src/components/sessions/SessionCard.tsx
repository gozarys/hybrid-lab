import type { TrainingSession } from '../../domain/types'
import { formatDuration } from '../../utils/format'

export function SessionCard({
  session,
  selected,
  onSelect,
}: {
  session: TrainingSession
  selected: boolean
  onSelect: (session: TrainingSession) => void
}) {
  return (
    <button
      type="button"
      className={`session-card ${selected ? 'selected' : ''}`}
      onClick={() => onSelect(session)}
      aria-label={`Sélectionner ${session.name}`}
    >
      <div className="session-card-main">
        <div className={`session-rpe ${session.plannedRpe >= 7 ? 'rpe-high' : session.plannedRpe >= 4 ? 'rpe-mid' : 'rpe-low'}`}>
          <span>RPE</span>
          <strong>{session.plannedRpe}</strong>
        </div>
        <div>
          <h3>{session.name}</h3>
          <p className="session-card-time">
            {session.time ? `${session.time} · ` : ''}{formatDuration(session.durationMinutes)}
          </p>
          {session.note ? <p className="session-card-note">{session.note}</p> : null}
          <p className="session-card-zones">{session.zones.join(' · ')}</p>
        </div>
      </div>
    </button>
  )
}
