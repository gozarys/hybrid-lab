export function formatDuration(minutes: number): string {
  const hours = Math.floor(minutes / 60)
  const remainder = minutes % 60
  return hours === 0 ? `${remainder} min` : `${hours} h${remainder ? ` ${remainder}` : ''}`
}
