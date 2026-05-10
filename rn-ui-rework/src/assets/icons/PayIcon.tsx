import React from 'react';
import Svg, {Circle, Path} from 'react-native-svg';

export function PayIcon() {
  return (
    <Svg width={28} height={28} viewBox="0 0 28 28" fill="none">
      <Circle cx={14} cy={14} r={13} fill="#0052FF" opacity={0.14} />
      <Path d="M14 8v12M8 14h12" stroke="#0052FF" strokeWidth={2.2} strokeLinecap="round" />
    </Svg>
  );
}
