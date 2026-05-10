import {buildFunnelDescription, bottomTabs, shouldShowBadge} from '../src/utils/bottomTabConfig';

describe('bottomTabConfig', () => {
  it('contains three core areas plus pay entry', () => {
    expect(bottomTabs.map(item => item.key)).toEqual(['Home', 'Transaction', 'Pay', 'Profile']);
  });

  it('shows badge only when count is positive', () => {
    expect(shouldShowBadge(2)).toBe(true);
    expect(shouldShowBadge(0)).toBe(false);
  });

  it('builds the expected funnel description', () => {
    expect(buildFunnelDescription()).toContain('付费入口点击');
  });
});
