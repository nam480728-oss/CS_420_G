import { StyleSheet, Text, View } from 'react-native';
import Button from './Button';

export default function ErrorView({ message, onRetry }) {
  return (
    <View style={styles.box}>
      <Text style={styles.text}>{message}</Text>
      <Button title="Thử lại" onPress={onRetry} />
    </View>
  );
}

const styles = StyleSheet.create({
  box: { padding: 16, gap: 8 },
  text: { color: '#DC2626', textAlign: 'center' },
});
