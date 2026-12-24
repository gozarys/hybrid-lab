import { ZONES, ZONE_LOADS } from '../../data/zones'
import type { Zone } from '../../domain/types'

function getStatus(value: number): string {
  if (value > 60) return 'surcharge'
  if (value >= 45) return 'équilibré'
  if (value >= 30) return 'optimal'
  return 'modéré'
}

function ZoneGauge({ zone, value }: { zone: Zone; value: number }) {
  const tone = value > 60 ? 'high' : value < 30 ? 'low' : 'balanced'

  return (
    <div className="zone-load-row">
      <div className="zone-load-label">
        <strong>{zone}</strong>
        <span className={`zone-load-status ${tone}`}>{value} % · {getStatus(value)}</span>
      </div>
      <div
        className="zone-load-track"
        role="progressbar"
        aria-label={`${zone}: ${value} pour cent, ${getStatus(value)}`}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={value}
      >
        <span className={`zone-load-fill ${tone}`} style={{ width: `${value}%` }} />
        <i className="zone-load-target" aria-hidden="true" />
      </div>
    </div>
  )
}

export function ZoneLoadPanel() {
  return (
    <section className="zone-load-panel" aria-labelledby="zone-load-title">
      <header>
        <h2 id="zone-load-title">Charge par zone</h2>
        <span>Cadre = zone cible</span>
      </header>
      <div className="zone-load-list">
        {ZONES.map((zone) => (
          <ZoneGauge key={zone} zone={zone} value={ZONE_LOADS[zone]} />
        ))}
      </div>
    </section>
  )
}
