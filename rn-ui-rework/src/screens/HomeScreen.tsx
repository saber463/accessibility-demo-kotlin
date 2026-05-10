import React from 'react';
import {Text, View} from 'react-native';

export function HomeScreen() {
  return (
    <View className="flex-1 bg-neutralBg px-4 pt-6">
      <Text className="text-2xl font-semibold text-text">首页</Text>
      <Text className="mt-2 text-base text-slate-500">首屏接口建议并行请求，并用 react-query 缓存 5 分钟。</Text>
    </View>
  );
}
