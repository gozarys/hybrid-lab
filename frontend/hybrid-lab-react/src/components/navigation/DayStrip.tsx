import { DAY_LABELS } from '../../data/week'
import { WEEK_DAYS } from '../../domain/metrics'
import type { DayId } from '../../domain/types'
import { SIMULATED_DATE } from '../../data/demo'

export function DayStrip({
  selectedDay,
  onSelect,
}: {
  selectedDay: DayId
  onSelect: (day: DayId) => void
}) {
  return (
    <nav className="day-strip" aria-label="Jours de la semaine">
      {WEEK_DAYS.map((day) => (
        <button
          type="button"
          key={day}
          className={`day-button ${selectedDay === day ? 'active' : ''} ${day === SIMULATED_DATE ? 'today' : ''}`}
          onClick={() => onSelect(day)}
          aria-current={selectedDay === day ? 'date' : undefined}
          aria-label={`${DAY_LABELS[day].short} ${DAY_LABELS[day].date}${day === SIMULATED_DATE ? ', aujourd’hui' : ''}`}
        >
          <span>{DAY_LABELS[day].short}</span>
          <strong>{DAY_LABELS[day].date}</strong>
          {day === SIMULATED_DATE ? <i aria-hidden="true" /> : null}
        </button>
      ))}
    </nav>
  )
}
