import React, {useMemo, useState} from 'react';
import {Pressable, Text, View} from 'react-native';
import {createBottomTabNavigator} from '@react-navigation/bottom-tabs';
import Animated, {useAnimatedStyle, useSharedValue, withSpring} from 'react-native-reanimated';
import {HomeScreen} from '../screens/HomeScreen';
import {TransactionScreen} from '../screens/TransactionScreen';
import {ProfileScreen} from '../screens/ProfileScreen';
import {tokens} from '../theme/tokens';
import {HomeIcon} from '../assets/icons/HomeIcon';
import {TransactionIcon} from '../assets/icons/TransactionIcon';
import {ProfileIcon} from '../assets/icons/ProfileIcon';
import {PayIcon} from '../assets/icons/PayIcon';
import {PayEntryModal} from '../components/PayEntryModal';
import {trackEvent} from '../services/analytics';
import {bottomTabs, shouldShowBadge} from '../utils/bottomTabConfig';

export type RootBottomTabParamList = {
  Home: undefined;
  Transaction: undefined;
  Profile: undefined;
};

const Tab = createBottomTabNavigator<RootBottomTabParamList>();

function TabBadge({count, redDot}: {count: number; redDot?: boolean}) {
  if (!shouldShowBadge(count) && !redDot) {
    return null;
  }
  return (
    <View className="absolute -right-3 -top-1 min-w-[16px] rounded-full bg-danger px-1.5 py-0.5">
      {shouldShowBadge(count) ? <Text className="text-[10px] font-semibold text-white">{count}</Text> : <View className="h-2 w-2 rounded-full bg-danger" />}
    </View>
  );
}

function AnimatedPayButton({onPress}: {onPress: () => void}) {
  const scale = useSharedValue(1);
  const animatedStyle = useAnimatedStyle(() => ({transform: [{scale: scale.value}]}));
  return (
    <Animated.View style={animatedStyle}>
      <Pressable
        accessibilityRole="button"
        onPressIn={() => { scale.value = withSpring(0.94); }}
        onPressOut={() => { scale.value = withSpring(1); }}
        onPress={onPress}
        className="-mt-7 h-16 w-16 items-center justify-center rounded-full bg-white"
        style={{shadowColor: '#0052FF', shadowOffset: {width: 0, height: 10}, shadowOpacity: 0.24, shadowRadius: 20, elevation: 8}}>
        <PayIcon />
      </Pressable>
    </Animated.View>
  );
}

export function BottomTabNavigator() {
  const [showPayModal, setShowPayModal] = useState(false);
  const config = useMemo(() => bottomTabs, []);

  return (
    <>
      <Tab.Navigator
        screenOptions={({route}) => {
          const current = config.find(item => item.key === route.name);
          return {
            headerShown: false,
            tabBarHideOnKeyboard: true,
            tabBarStyle: {
              height: tokens.tabBar.height + tokens.tabBar.safeBottom,
              paddingBottom: tokens.tabBar.safeBottom,
              paddingTop: 8,
              backgroundColor: tokens.colors.surface,
              borderTopWidth: 1,
              borderTopColor: tokens.colors.border,
            },
            tabBarLabel: ({focused}) => (
              <Text style={{fontSize: 12, fontWeight: focused ? '700' : '500', color: focused ? tokens.colors.primary : tokens.colors.textSecondary}}>
                {current?.label ?? route.name}
              </Text>
            ),
            tabBarIcon: ({focused}) => {
              const color = focused ? tokens.colors.primary : tokens.colors.textSecondary;
              if (route.name === 'Home') {
                return <View><HomeIcon color={color} /><TabBadge count={0} /></View>;
              }
              if (route.name === 'Transaction') {
                return <View><TransactionIcon color={color} /><TabBadge count={2} redDot /></View>;
              }
              return <View><ProfileIcon color={color} /></View>;
            },
          };
        }}>
        <Tab.Screen
          name="Home"
          component={HomeScreen}
          listeners={{
            tabPress: async () => { await trackEvent(config[0].analytics, {source: 'bottom_tab'}); },
          }}
        />
        <Tab.Screen
          name="Transaction"
          component={TransactionScreen}
          listeners={{
            tabPress: async () => { await trackEvent(config[1].analytics, {source: 'bottom_tab'}); },
          }}
          options={{
            tabBarButton: props => (
              <View className="flex-1 items-center justify-center">
                <Pressable {...props} className="items-center justify-center" />
              </View>
            ),
          }}
        />
        <Tab.Screen
          name="Profile"
          component={ProfileScreen}
          listeners={{
            tabPress: async () => { await trackEvent(config[3].analytics, {source: 'bottom_tab'}); },
          }}
          options={{
            tabBarButton: props => (
              <View className="flex-1 items-center justify-center">
                <Pressable {...props} className="items-center justify-center" />
              </View>
            ),
          }}
        />
      </Tab.Navigator>

      <View pointerEvents="box-none" style={{position: 'absolute', bottom: tokens.tabBar.safeBottom + 14, alignSelf: 'center'}}>
        <AnimatedPayButton
          onPress={async () => {
            await trackEvent(config[2].analytics, {source: 'bottom_tab_fab'});
            setShowPayModal(true);
          }}
        />
      </View>
      <PayEntryModal visible={showPayModal} onClose={() => setShowPayModal(false)} />
    </>
  );
}
