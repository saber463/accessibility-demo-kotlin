import React from 'react';
import Svg, {Circle, Path} from 'react-native-svg';

export function ProfileIcon({color}: {color: string}) {
  return (
    <Svg width={24} height={24} viewBox="0 0 24 24" fill="none">
      <Circle cx={12} cy={8} r={4} stroke={color} strokeWidth={2} />
      <Path d="M5 20c1.5-3.5 4.1-5 7-5s5.5 1.5 7 5" stroke={color} strokeWidth={2} strokeLinecap="round" />
    </Svg>
  );
}
