import React from 'react';
import {Text, View} from 'react-native';

export function TransactionScreen() {
  return (
    <View className="flex-1 bg-neutralBg px-4 pt-6">
      <Text className="text-2xl font-semibold text-text">交易</Text>
      <Text className="mt-2 text-base text-slate-500">这里承载核心收费与交易流程，底部栏需持续可见。</Text>
    </View>
  );
}
