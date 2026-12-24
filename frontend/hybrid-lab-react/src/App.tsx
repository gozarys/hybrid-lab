import { useMemo, useState } from 'react'
import { BottomNav } from './components/navigation/BottomNav'
import type { MobileTab } from './components/navigation/BottomNav'
import { DEMO_FEELING, DEMO_SESSIONS, SIMULATED_DATE } from './data/demo'
import { proposeAdaptations } from './domain/adaptation'
import type { DayId, TrainingSession } from './domain/types'
import { ChargeView } from './features/charge/ChargeView'
import { DayView } from './features/day/DayView'
import { WeekView } from './features/week/WeekView'
import { DesktopView } from './features/desktop/DesktopView'
import { loadSessions, saveSessions } from './storage/localStorage'

function App() {
  const [sessions, setSessions] = useState<TrainingSession[]>(() =>
    loadSessions(DEMO_SESSIONS),
  )
  const [tab, setTab] = useState<MobileTab>('jour')
  const [selectedDay, setSelectedDay] = useState<DayId>(SIMULATED_DATE)
  const [proposalOpen, setProposalOpen] = useState(false)
  const proposal = useMemo(
    () => proposeAdaptations(sessions, DEMO_FEELING, null).find((item) => item.rule === 4),
    [sessions],
  )

  const onProposalDecision = (accepted: boolean) => {
    if (accepted && proposal) {
      setSessions(proposal.updatedSessions)
      saveSessions(proposal.updatedSessions)
    }
    setProposalOpen(false)
  }

  return (
    <>
      <main className="mobile-app">
        {tab === 'jour' ? (
          <DayView
            sessions={sessions}
            selectedDay={selectedDay}
            setSelectedDay={setSelectedDay}
            proposal={proposal}
            proposalOpen={proposalOpen}
            setProposalOpen={setProposalOpen}
            onProposalDecision={onProposalDecision}
          />
        ) : tab === 'semaine' ? (
          <WeekView sessions={sessions} />
        ) : (
          <ChargeView sessions={sessions} />
        )}
        <BottomNav tab={tab} onChange={setTab} />
      </main>
      <DesktopView
        sessions={sessions}
        proposal={proposal}
        proposalOpen={proposalOpen}
        setProposalOpen={setProposalOpen}
        onProposalDecision={onProposalDecision}
      />
    </>
  )
}

export default App
