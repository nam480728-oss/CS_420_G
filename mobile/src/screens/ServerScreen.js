import { useState } from 'react';
import { StyleSheet, Text, TextInput, View } from 'react-native';
import Button from '../components/Button';
import { checkHealth } from '../services/api';
import { DEFAULT_SERVER } from '../config';
import { cleanAddress, getServer, saveServer } from '../services/server';
import { connect } from '../services/socket';
import { notify } from '../utils/notify';

export default function ServerScreen({ navigation }) {
  const [address, setAddress] = useState(getServer() || DEFAULT_SERVER);
  const [busy, setBusy] = useState(false);

  const apply = async (value) => {
    await saveServer(value);
    connect();
    navigation.popTo('TableMap');
  };

  const useServer = async () => {
    const value = cleanAddress(address);
    if (!value) return notify('Nhập IP của máy server');
    setBusy(true);
    try {
      await checkHealth(value);
      await apply(value);
    } catch (e) {
      notify(e.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <View style={styles.screen}>
      <Text>IP của máy chạy server (cùng Wi-Fi với điện thoại)</Text>
      <TextInput
        style={styles.input}
        value={address}
        onChangeText={setAddress}
        autoCapitalize="none"
        autoCorrect={false}
        placeholder="192.168.1.14"
      />
      <Button title={busy ? 'Đang thử…' : 'Kết nối server'} onPress={useServer} disabled={busy} />
      <Button title="Dùng dữ liệu mẫu" onPress={() => apply('')} disabled={busy} />
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { padding: 24, gap: 12 },
  input: { borderWidth: 1, borderColor: '#D1D5DB', borderRadius: 8, padding: 12, backgroundColor: '#fff' },
});
