import { Pressable, StyleSheet, Text } from 'react-native';
import { COLORS } from '../utils/format';

export default function Button({ title, onPress, disabled }) {
  return (
    <Pressable
      style={[styles.button, disabled && styles.disabled]}
      onPress={onPress}
      disabled={disabled}
    >
      <Text style={styles.text}>{title}</Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: { backgroundColor: COLORS.primary, borderRadius: 8, padding: 14, alignItems: 'center' },
  disabled: { opacity: 0.4 },
  text: { color: '#fff', fontWeight: 'bold', fontSize: 16 },
});
