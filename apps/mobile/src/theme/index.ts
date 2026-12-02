// Low-literacy friendly: large type, big touch targets, high contrast.
export const theme = {
  colors: {
    primary: '#E65100',
    primaryText: '#FFFFFF',
    text: '#1A1A1A',
    muted: '#6B6B6B',
    background: '#FFFFFF',
    surface: '#FFF3E0',
    success: '#2E7D32',
    whatsapp: '#25D366',
  },
  spacing: (n: number) => n * 8,
  font: { body: 18, title: 24, huge: 32 },
  touchTarget: 56,
} as const;
