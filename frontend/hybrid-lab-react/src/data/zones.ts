import type { Zone } from '../domain/types'

export const ZONES: Zone[] = [
  'Haut du corps',
  'Bas du corps',
  'Core/HIIT',
  'Endurance',
]

export const ZONE_LOADS: Record<Zone, number> = {
  'Bas du corps': 72,
  Endurance: 45,
  'Haut du corps': 42,
  'Core/HIIT': 28,
}
