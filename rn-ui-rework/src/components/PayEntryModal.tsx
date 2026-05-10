import React from 'react';
import {Modal, Pressable, Text, View} from 'react-native';
import {trackEvent, analyticsEvents} from '../services/analytics';

export function PayEntryModal({visible, onClose}: {visible: boolean; onClose: () => void}) {
  return (
    <Modal visible={visible} transparent animationType="slide" onRequestClose={onClose}>
      <View className="flex-1 justify-end bg-black/40 px-4 pb-8">
        <View className="rounded-[20px] bg-white p-5">
          <Text className="text-xl font-semibold text-text">付费转化入口</Text>
          <Text className="mt-2 text-sm leading-6 text-slate-500">此处接付费弹窗、套餐说明与支付链路；点击主按钮即记录 pay_show / pay_success 事件。</Text>
          <Pressable
            className="mt-5 h-12 items-center justify-center rounded-full bg-primary"
            onPress={async () => {
              await trackEvent(analyticsEvents.paySuccess, {entry: 'bottom_tab'});
              onClose();
            }}>
            <Text className="text-base font-semibold text-white">立即付费</Text>
          </Pressable>
          <Pressable className="mt-3 h-12 items-center justify-center rounded-full bg-neutralBg" onPress={onClose}>
            <Text className="text-base font-medium text-text">稍后再说</Text>
          </Pressable>
        </View>
      </View>
    </Modal>
  );
}
