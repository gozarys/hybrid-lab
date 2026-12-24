import type { TrainingSession } from '../domain/types'

const STORAGE_KEY = 'hybrid-lab:sessions'
const LEGACY_STORAGE_KEY = 'kinetic-board:sessions'

export function loadSessions(fallback: TrainingSession[]): TrainingSession[] {
  try {
    const stored = localStorage.getItem(STORAGE_KEY) ?? localStorage.getItem(LEGACY_STORAGE_KEY)
    if (!stored) return fallback
    const sessions = JSON.parse(stored) as TrainingSession[]
    if (!localStorage.getItem(STORAGE_KEY)) {
      localStorage.setItem(STORAGE_KEY, stored)
      localStorage.removeItem(LEGACY_STORAGE_KEY)
    }
    return sessions
  } catch {
    return fallback
  }
}

export function saveSessions(sessions: TrainingSession[]): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(sessions))
}
