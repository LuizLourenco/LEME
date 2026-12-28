// Alpine no build CSP: os componentes são registrados aqui, não escritos no HTML.
document.addEventListener('alpine:init', () => {
  Alpine.data('alternar', () => ({
    aberto: false,
    trocar() { this.aberto = !this.aberto },
  }))
})
