export type MobileTab = 'jour' | 'semaine' | 'charge'

export function BottomNav({
  tab,
  onChange,
}: {
  tab: MobileTab
  onChange: (tab: MobileTab) => void
}) {
  return (
    <nav className="bottom-nav" aria-label="Navigation principale">
      <button type="button" className={tab === 'jour' ? 'active' : ''} onClick={() => onChange('jour')}>
        <span>Jour</span>
      </button>
      <button type="button" className={tab === 'semaine' ? 'active' : ''} onClick={() => onChange('semaine')}>
        <span>Semaine</span>
      </button>
      <button type="button" className={tab === 'charge' ? 'active' : ''} onClick={() => onChange('charge')}>
        <span>Charge</span>
      </button>
    </nav>
  )
}
