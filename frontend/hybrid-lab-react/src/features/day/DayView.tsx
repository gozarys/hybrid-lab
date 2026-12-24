import { Plus } from 'lucide-react'
import { useState } from 'react'
import { DayStrip } from '../../components/navigation/DayStrip'
import { SessionCard } from '../../components/sessions/SessionCard'
import { SIMULATED_DATE } from '../../data/demo'
import { DAY_LABELS, DAY_NAMES } from '../../data/week'
import { ZONES } from '../../data/zones'
import type { AdaptationProposal, DayId, TrainingSession } from '../../domain/types'
import { AdaptationNotice } from '../adaptation/AdaptationNotice'
import { ProposalPanel } from '../adaptation/ProposalPanel'

export function DayView({
  sessions,
  selectedDay,
  setSelectedDay,
  proposal,
  proposalOpen,
  setProposalOpen,
  onProposalDecision,
}: {
  sessions: TrainingSession[]
  selectedDay: DayId
  setSelectedDay: (day: DayId) => void
  proposal: AdaptationProposal | undefined
  proposalOpen: boolean
  setProposalOpen: (open: boolean) => void
  onProposalDecision: (accepted: boolean) => void
}) {
  const [selectedSessionId, setSelectedSessionId] = useState<string | null>(null)
  const daySessions = sessions.filter((session) => session.day === selectedDay)
  const recovering = ZONES.filter(
    (zone) => !daySessions.some((session) => session.zones.includes(zone)),
  )

  return (
    <div className="mobile-view day-view">
      <header className="mobile-header">
        <div>
          <span>hybrid-lab</span>
          <h1>{selectedDay === SIMULATED_DATE ? "Aujourd’hui" : `${DAY_NAMES[selectedDay]} ${DAY_LABELS[selectedDay].date}`}</h1>
        </div>
        <button type="button" className="icon-button" aria-label="Ajouter une séance">
          <Plus size={30} />
        </button>
      </header>

      <DayStrip selectedDay={selectedDay} onSelect={setSelectedDay} />

      {proposalOpen && proposal ? (
        <ProposalPanel
          proposal={proposal}
          onAccept={() => onProposalDecision(true)}
          onRefuse={() => onProposalDecision(false)}
        />
      ) : proposal ? (
        <AdaptationNotice onOpen={() => setProposalOpen(true)} />
      ) : null}

      {daySessions.length > 0 ? (
        <section className="session-list" aria-label="Séances du jour">
          <h2 className="day-session-heading">
            {DAY_NAMES[selectedDay]} {DAY_LABELS[selectedDay].date} déc. · {daySessions.length} {daySessions.length === 1 ? 'séance' : 'séances'}
          </h2>
          {daySessions.map((session) => (
            <SessionCard
              key={session.id}
              session={session}
              selected={selectedSessionId === session.id}
              onSelect={(selected) => setSelectedSessionId(selected.id)}
            />
          ))}
        </section>
      ) : (
        <div className="empty-day" aria-label="Aucune séance prévue">
          <span className="empty-day-mark" />
        </div>
      )}

      <section className="recovering-section" aria-labelledby="recovering-title">
        <h2 id="recovering-title">Zones qui récupèrent</h2>
        <div className="zone-pills">
          {recovering.map((zone) => (
            <span key={zone}>{zone}</span>
          ))}
        </div>
      </section>
    </div>
  )
}
