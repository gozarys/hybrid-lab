import { AlertTriangle, ChevronRight } from 'lucide-react'
import type { AdaptationProposal } from '../../domain/types'

export function ProposalPanel({
  proposal,
  onAccept,
  onRefuse,
}: {
  proposal: AdaptationProposal
  onAccept: () => void
  onRefuse: () => void
}) {
  return (
    <section className="proposal-panel" aria-labelledby="proposal-title">
      <div className="proposal-heading">
        <AlertTriangle size={20} aria-hidden="true" />
        <h2 id="proposal-title">{proposal.title}</h2>
      </div>
      <p>{proposal.explanation}</p>
      <div className="proposal-before-after">
        <div>
          <span>Avant</span>
          <strong>{proposal.beforeUa} UA</strong>
        </div>
        <ChevronRight size={18} aria-hidden="true" />
        <div>
          <span>Après</span>
          <strong>{proposal.afterUa} UA</strong>
        </div>
      </div>
      <div className="proposal-actions">
        <button type="button" className="button-secondary" onClick={onRefuse}>Refuser</button>
        <button type="button" className="button-primary" onClick={onAccept}>Accepter</button>
      </div>
    </section>
  )
}
