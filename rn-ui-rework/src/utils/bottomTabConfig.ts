﻿import {analyticsEvents} from '../services/analytics';

export const bottomTabs = [
  {key: 'Home', label: '首页', analytics: analyticsEvents.tabHome, badge: 0, redDot: false},
  {key: 'Transaction', label: '交易', analytics: analyticsEvents.tabTransaction, badge: 2, redDot: true},
  {key: 'Pay', label: '付费', analytics: analyticsEvents.payShow, badge: 0, redDot: false},
  {key: 'Profile', label: '我的', analytics: analyticsEvents.tabProfile, badge: 0, redDot: false},
] as const;

export function shouldShowBadge(count: number) {
  return count > 0;
}

export function buildFunnelDescription() {
  return '底部Tab曝光 -> 付费入口点击 -> 支付完成';
}
