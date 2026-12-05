import { useCallback, useEffect, useRef, useState } from 'react';
import { FlatList, KeyboardAvoidingView, Pressable, ScrollView, StyleSheet, Text, TextInput, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useHeaderHeight } from '@react-navigation/elements';
import Button from '../components/Button';
import ErrorView from '../components/ErrorView';
import { addItems, createOrder, getMenuItems } from '../services/api';
import { useServerEvent } from '../services/socket';
import { COLORS, formatMoney } from '../utils/format';
import { notify } from '../utils/notify';
import { loadWaiter } from '../utils/waiter';

export default function MenuScreen({ navigation, route }) {
  const { tableId, orderId } = route.params; // có orderId = thêm món vào bàn đang có khách
  const headerHeight = useHeaderHeight();
  const [menu, setMenu] = useState([]);
  const [category, setCategory] = useState('');
  const [cart, setCart] = useState({}); // { [menuItemId]: { quantity, note } }
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);
  const lock = useRef(false); // chặn bấm Gửi 2 lần liên tiếp

  const load = useCallback(async () => {
    try {
      const items = await getMenuItems();
      setMenu(items);
      setCategory((current) => current || items[0]?.category || '');
      setError('');
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  useServerEvent(({ type }) => {
    if (type === 'RECONNECTED') load();
  });

  const change = (id, delta) =>
    setCart((current) => {
      const line = current[id] || { quantity: 0, note: '' };
      const quantity = Math.min(50, line.quantity + delta);
      const next = { ...current, [id]: { ...line, quantity } };
      if (quantity <= 0) delete next[id];
      return next;
    });

  const setNote = (id, note) => setCart((current) => ({ ...current, [id]: { ...current[id], note } }));

  const lines = Object.entries(cart).map(([id, line]) => ({ menuItemId: Number(id), ...line }));
  const count = lines.reduce((sum, l) => sum + l.quantity, 0);
  const total = lines.reduce(
    (sum, l) => sum + l.quantity * (menu.find((m) => m.id === l.menuItemId)?.price || 0),
    0
  );

  const send = async () => {
    if (lock.current) return;
    lock.current = true;
    setSending(true);
    try {
      const order = orderId
        ? await addItems(orderId, lines)
        : await createOrder({ tableId, waiterName: await loadWaiter(), note: '', items: lines });
      setCart({});
      notify('Đã gửi order');
      navigation.popTo('TableDetail', { orderId: order.id });
    } catch (e) {
      notify(e.code === 'ORDER_NOT_OPEN' ? 'Bàn đã thanh toán' : e.message);
      if (e.code === 'TABLE_OCCUPIED' || e.code === 'ORDER_NOT_OPEN') navigation.popTo('TableMap');
      else if (e.code === 'MENU_ITEM_UNAVAILABLE') load(); // giữ giỏ để nhân viên bỏ món hết
    } finally {
      lock.current = false;
      setSending(false);
    }
  };

  const categories = [...new Set(menu.map((m) => m.category))];

  const renderItem = ({ item }) => {
    const line = cart[item.id];
    return (
      <View style={styles.item}>
        <View style={styles.row}>
          <Text style={styles.icon}>🍽️</Text>
          <View style={[styles.info, !item.available && styles.faded]}>
            <Text style={styles.name}>{item.name}</Text>
            <Text>{item.available ? formatMoney(item.price) : 'Hết món'}</Text>
          </View>
          {line ? (
            <>
              <Pressable style={styles.step} onPress={() => change(item.id, -1)}>
                <Text style={styles.stepText}>−</Text>
              </Pressable>
              <Text style={styles.quantity}>{line.quantity}</Text>
            </>
          ) : null}
          <Pressable
            style={[styles.step, !item.available && styles.faded]}
            disabled={!item.available}
            onPress={() => change(item.id, 1)}
          >
            <Text style={styles.stepText}>+</Text>
          </Pressable>
        </View>
        {line ? (
          <TextInput
            style={styles.note}
            placeholder="Ghi chú (vd: ít hành)"
            maxLength={255}
            value={line.note}
            onChangeText={(text) => setNote(item.id, text)}
          />
        ) : null}
      </View>
    );
  };

  return (
    <SafeAreaView style={styles.screen} edges={['bottom']}>
      <KeyboardAvoidingView style={styles.screen} behavior="padding" keyboardVerticalOffset={headerHeight}>
        <ScrollView horizontal style={styles.tabs}>
          {categories.map((c) => (
            <Pressable key={c} style={[styles.tab, c === category && styles.tabActive]} onPress={() => setCategory(c)}>
              <Text style={c === category && styles.tabTextActive}>{c}</Text>
            </Pressable>
          ))}
        </ScrollView>
        {error ? <ErrorView message={error} onRetry={load} /> : null}
        <FlatList
          style={styles.screen}
          data={menu.filter((m) => m.category === category)}
          keyExtractor={(m) => String(m.id)}
          renderItem={renderItem}
          keyboardShouldPersistTaps="handled"
        />
        <View style={styles.cart}>
          <Text style={styles.name}>
            {count} món · {formatMoney(total)}
          </Text>
          <Button title={sending ? 'Đang gửi…' : 'Gửi order'} onPress={send} disabled={!count || sending} />
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  tabs: { flexGrow: 0, padding: 8 },
  tab: { paddingVertical: 8, paddingHorizontal: 16, borderRadius: 20, backgroundColor: '#E5E7EB', marginRight: 8 },
  tabActive: { backgroundColor: COLORS.primary },
  tabTextActive: { color: '#fff', fontWeight: 'bold' },
  item: { backgroundColor: '#fff', padding: 12, marginHorizontal: 8, marginBottom: 8, borderRadius: 8, gap: 8 },
  row: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  icon: { fontSize: 28 },
  info: { flex: 1 },
  faded: { opacity: 0.35 },
  name: { fontSize: 16, fontWeight: 'bold' },
  step: { width: 36, height: 36, borderRadius: 18, backgroundColor: COLORS.primary, alignItems: 'center', justifyContent: 'center' },
  stepText: { color: '#fff', fontSize: 20 },
  quantity: { minWidth: 24, textAlign: 'center', fontSize: 16 },
  note: { borderWidth: 1, borderColor: '#D1D5DB', borderRadius: 6, padding: 8 },
  cart: { padding: 12, gap: 8, borderTopWidth: 1, borderColor: '#D1D5DB', backgroundColor: '#fff' },
});
