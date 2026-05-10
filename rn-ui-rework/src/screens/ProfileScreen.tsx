import React from 'react';
import {Text, View} from 'react-native';

export function ProfileScreen() {
  return (
    <View className="flex-1 bg-neutralBg px-4 pt-6">
      <Text className="text-2xl font-semibold text-text">我的</Text>
      <Text className="mt-2 text-base text-slate-500">账号、权益、订单、支付状态与设置入口统一归档。</Text>
    </View>
  );
}
