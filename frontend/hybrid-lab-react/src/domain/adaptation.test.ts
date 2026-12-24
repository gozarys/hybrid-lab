import { describe, expect, it } from 'vitest'
import { DEMO_FEELING, DEMO_SESSIONS } from '../data/demo'
import { proposeAdaptations, findZoneOverload } from './adaptation'
import { getTrainingMetrics } from './metrics'

describe('règles d’adaptation', () => {
  it('propose de remplacer le HIIT bas du corps par la mobilité', () => {
    const overload = findZoneOverload(DEMO_SESSIONS, 'Bas du corps')
    expect(overload?.id).toBe('ven-hiit-bas')

    const proposals = proposeAdaptations(DEMO_SESSIONS, DEMO_FEELING, null)
    const ruleFour = proposals.find((proposal) => proposal.rule === 4)
    expect(ruleFour).toBeDefined()
    expect(ruleFour?.sessionId).toBe('ven-hiit-bas')
  })

  it('arrive à 2355 UA après acceptation de la règle 4', () => {
    const ruleFour = proposeAdaptations(DEMO_SESSIONS, DEMO_FEELING, null)
      .find((proposal) => proposal.rule === 4)
    expect(ruleFour).toBeDefined()
    expect(getTrainingMetrics(ruleFour?.updatedSessions ?? DEMO_SESSIONS).loadUa).toBe(2355)
  })

  it('la douleur stoppe toute adaptation automatique', () => {
    const proposals = proposeAdaptations(
      DEMO_SESSIONS,
      { fatigue: 3, sleep: 'mauvais', pain: true, painZone: 'Bas du corps' },
      null,
    )
    expect(proposals).toHaveLength(1)
    expect(proposals[0].rule).toBe(1)
  })
})
