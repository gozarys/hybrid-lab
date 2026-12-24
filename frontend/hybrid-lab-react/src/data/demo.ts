import type { DailyFeeling, TrainingSession } from '../domain/types'

export const SIMULATED_DATE = '2026-12-24'

export const DEMO_SESSIONS: TrainingSession[] = [
  { id: 'lun-escalade', day: '2026-12-21', name: 'Escalade bloc', zones: ['Haut du corps'], time: '18:30', durationMinutes: 90, plannedRpe: 7, priority: 2 },
  { id: 'lun-gainage', day: '2026-12-21', name: 'Gainage postural', zones: ['Core/HIIT'], time: null, durationMinutes: 20, plannedRpe: 3, priority: 2 },
  { id: 'mar-course', day: '2026-12-22', name: 'Course fractionnée 30/30', zones: ['Bas du corps'], time: '12:30', durationMinutes: 50, plannedRpe: 8, priority: 2 },
  { id: 'mer-footing', day: '2026-12-23', name: 'Footing EF (Z2)', zones: ['Endurance'], time: '08:00', durationMinutes: 40, plannedRpe: 2, priority: 2, note: 'Allure facile' },
  { id: 'mer-renforcement', day: '2026-12-23', name: 'Renforcement', zones: ['Haut du corps'], time: '12:15', durationMinutes: 45, plannedRpe: 5, priority: 1, note: 'Haltérophilie, tirage' },
  { id: 'jeu-padel', day: '2026-12-24', name: 'Padel double', zones: ['Haut du corps', 'Bas du corps'], time: '19:00', durationMinutes: 90, plannedRpe: 5, priority: 1, zoneRpe: { 'Haut du corps': 4, 'Bas du corps': 6 } },
  { id: 'ven-hiit-bas', day: '2026-12-25', name: 'HIIT bas du corps', zones: ['Bas du corps'], time: '18:00', durationMinutes: 35, plannedRpe: 7, priority: 3 },
  { id: 'ven-hiit-core', day: '2026-12-25', name: 'HIIT Tabata', zones: ['Core/HIIT'], time: '18:35', durationMinutes: 25, plannedRpe: 6, priority: 3 },
  { id: 'sam-longue', day: '2026-12-26', name: 'Sortie longue Z1-Z2', zones: ['Endurance'], time: '09:30', durationMinutes: 90, plannedRpe: 3, priority: 3 },
  { id: 'dim-recuperation', day: '2026-12-27', name: 'Récupération active', zones: ['Endurance'], time: null, durationMinutes: 30, plannedRpe: 1, priority: 2 },
]

export const DEMO_FEELING: DailyFeeling = {
  fatigue: 1,
  sleep: 'bon',
  pain: false,
}
