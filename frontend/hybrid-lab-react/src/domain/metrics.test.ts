import { describe, expect, it } from 'vitest'
import { DEMO_SESSIONS } from '../data/demo'
import { averageRpe, getTrainingMetrics, monotonicity, sessionLoad, weeklyLoad } from './metrics'

describe('métriques d’entraînement', () => {
  it('calcule la charge d’une séance', () => {
    expect(sessionLoad(DEMO_SESSIONS[0])).toBe(630)
  })

  it('reproduit les objectifs des données de démonstration', () => {
    const metrics = getTrainingMetrics(DEMO_SESSIONS)
    expect(weeklyLoad(DEMO_SESSIONS)).toBe(2540)
    expect(metrics.durationMinutes).toBe(515)
    expect(metrics.sessionCount).toBe(10)
    expect(averageRpe(DEMO_SESSIONS)).toBeCloseTo(4.932, 2)
    expect(monotonicity(DEMO_SESSIONS)).toBeCloseTo(1.82, 2)
  })

  it('donne une monotonie nulle si toutes les charges quotidiennes sont égales', () => {
    const sessions = DEMO_SESSIONS
      .filter((session, index, all) => all.findIndex((candidate) => candidate.day === session.day) === index)
      .map((session) => ({ ...session, durationMinutes: 10, plannedRpe: 5 }))
    expect(monotonicity(sessions)).toBe(0)
  })
})
