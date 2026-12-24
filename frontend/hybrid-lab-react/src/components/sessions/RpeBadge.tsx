function rpeClass(rpe: number): string {
  if (rpe <= 3) return 'rpe-low'
  if (rpe <= 6) return 'rpe-mid'
  return 'rpe-high'
}

export function RpeBadge({ rpe, label }: { rpe: number; label?: string }) {
  return <span className={`rpe-badge ${rpeClass(rpe)}`}>{label ?? `RPE ${rpe}`}</span>
}
