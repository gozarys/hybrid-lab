export function AdaptationNotice({ onOpen }: { onOpen: () => void }) {
  return (
    <aside className="adaptation-notice" aria-label="Alerte d’adaptation">
      <p><strong>Bas du corps surchargé.</strong> Adaptez le HIIT de vendredi.</p>
      <button type="button" onClick={onOpen}>Adapter</button>
    </aside>
  )
}
