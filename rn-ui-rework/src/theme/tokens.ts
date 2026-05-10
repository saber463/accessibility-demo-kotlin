export const tokens = {
  colors: {
    primary: '#0052FF',
    accent: '#FFAB00',
    neutralBg: '#F5F7FA',
    surface: '#FFFFFF',
    text: '#111827',
    textSecondary: '#6B7280',
    border: '#E5E7EB',
    danger: '#E11D48',
    success: '#16A34A',
  },
  radii: {
    md: 12,
    lg: 16,
    xl: 20,
    full: 999,
  },
  spacing: {
    xs: 4,
    sm: 8,
    md: 16,
    lg: 24,
    xl: 32,
  },
  tabBar: {
    height: 56,
    fabSize: 64,
    safeBottom: 18,
  },
  shadows: {
    card: '0px 8px 24px rgba(15, 23, 42, 0.08)',
    fab: '0px 12px 30px rgba(0, 82, 255, 0.28)',
  },
};

export type AppTokens = typeof tokens;
