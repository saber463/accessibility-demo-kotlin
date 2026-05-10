export const analyticsEvents = {
  tabHome: 'tab_home',
  tabTransaction: 'tab_transaction',
  tabProfile: 'tab_profile',
  payShow: 'pay_show',
  paySuccess: 'pay_success',
} as const;

export async function trackEvent(name: string, params?: Record<string, unknown>) {
  console.log('[analytics]', name, params ?? {});
}
