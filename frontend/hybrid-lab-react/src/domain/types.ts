export type Zone = 'Haut du corps' | 'Bas du corps' | 'Core/HIIT' | 'Endurance'

export type DayId =
  | '2026-12-21'
  | '2026-12-22'
  | '2026-12-23'
  | '2026-12-24'
  | '2026-12-25'
  | '2026-12-26'
  | '2026-12-27'

export type Priority = 1 | 2 | 3

export interface TrainingSession {
  id: string
  day: DayId
  name: string
  zones: Zone[]
  time: string | null
  durationMinutes: number
  plannedRpe: number
  priority: Priority
  realizedRpe?: number
  zoneRpe?: Partial<Record<Zone, number>>
  note?: string
}

export interface DailyFeeling {
  fatigue: 0 | 1 | 2 | 3
  sleep: 'mauvais' | 'moyen' | 'bon'
  pain: boolean
  painZone?: Zone
}

export interface TrainingMetrics {
  sessionCount: number
  durationMinutes: number
  loadUa: number
  averageRpe: number
  monotonicity: number
  constraint: number
  dailyLoads: Record<DayId, number>
}

export interface AdaptationProposal {
  id: string
  rule: 1 | 2 | 3 | 4 | 5 | 6 | 7
  title: string
  explanation: string
  beforeUa: number
  afterUa: number
  sessionId?: string
  kind: 'replace-session' | 'reduce-rpe' | 'reduce-volume' | 'stop' | 'lower-target'
  updatedSessions: TrainingSession[]
  targetUa?: number
}
