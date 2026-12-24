import type { DayId } from '../domain/types'
import { WEEK_DAYS } from '../domain/metrics'

export { WEEK_DAYS }

export const DAY_LABELS: Record<DayId, { short: string; date: string }> = {
  '2026-12-21': { short: 'Lun', date: '21' },
  '2026-12-22': { short: 'Mar', date: '22' },
  '2026-12-23': { short: 'Mer', date: '23' },
  '2026-12-24': { short: 'Jeu', date: '24' },
  '2026-12-25': { short: 'Ven', date: '25' },
  '2026-12-26': { short: 'Sam', date: '26' },
  '2026-12-27': { short: 'Dim', date: '27' },
}

export const DAY_INITIALS: Record<DayId, string> = {
  '2026-12-21': 'L',
  '2026-12-22': 'M',
  '2026-12-23': 'M',
  '2026-12-24': 'J',
  '2026-12-25': 'V',
  '2026-12-26': 'S',
  '2026-12-27': 'D',
}

export const DAY_NAMES: Record<DayId, string> = {
  '2026-12-21': 'Lundi',
  '2026-12-22': 'Mardi',
  '2026-12-23': 'Mercredi',
  '2026-12-24': 'Jeudi',
  '2026-12-25': 'Vendredi',
  '2026-12-26': 'Samedi',
  '2026-12-27': 'Dimanche',
}
