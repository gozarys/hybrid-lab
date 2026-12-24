import { getTrainingMetrics } from '../../domain/metrics'
import type { TrainingSession } from '../../domain/types'
import { ZoneLoadPanel } from './ZoneLoadPanel'

export function ChargeView({ sessions }: { sessions: TrainingSession[] }) {
  const metrics = getTrainingMetrics(sessions)

  return (
    <div className="mobile-view">
      <header className="mobile-header simple">
        <div>
          <span>Semaine du 21 au 27 décembre</span>
          <h1>Charge</h1>
        </div>
      </header>
      <section className="charge-overview">
        <div>
          <span>s-RPE</span>
          <strong>{metrics.loadUa}</strong>
          <small>UA</small>
        </div>
        <div>
          <span>RPE moyen</span>
          <strong>{metrics.averageRpe.toFixed(1)}</strong>
          <small>/ 10</small>
        </div>
        <div>
          <span>Monotonie</span>
          <strong>{metrics.monotonicity.toFixed(2)}</strong>
        </div>
      </section>
      <ZoneLoadPanel />
    </div>
  )
}
