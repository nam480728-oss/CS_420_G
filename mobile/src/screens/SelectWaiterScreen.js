import { StyleSheet, Text, View } from 'react-native';
import Button from '../components/Button';
import { WAITERS } from '../config';
import { saveWaiter } from '../utils/waiter';

export default function SelectWaiterScreen({ navigation }) {
  const choose = async (name) => {
    await saveWaiter(name);
    navigation.reset({ index: 0, routes: [{ name: 'TableMap' }] });
  };

  return (
    <View style={styles.screen}>
      <Text style={styles.title}>Bạn là ai?</Text>
      {WAITERS.map((name) => (
        <Button key={name} title={name} onPress={() => choose(name)} />
      ))}
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, padding: 24, gap: 12, justifyContent: 'center' },
  title: { fontSize: 20, fontWeight: 'bold', textAlign: 'center' },
});
