import { StyleSheet, Text } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useConnected } from '../services/socket';

export default function ConnectionBanner() {
  const connected = useConnected();
  const insets = useSafeAreaInsets();
  if (connected) return null;
  return (
    <Text style={[styles.banner, { paddingTop: insets.top + 8 }]}>
      Mất kết nối – đang kết nối lại…
    </Text>
  );
}

const styles = StyleSheet.create({
  banner: {
    position: 'absolute', top: 0, left: 0, right: 0, paddingBottom: 8, pointerEvents: 'none',
    textAlign: 'center', backgroundColor: '#DC2626', color: '#fff', fontWeight: 'bold',
  },
});
