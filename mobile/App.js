import { useEffect, useState } from 'react';
import { StatusBar } from 'expo-status-bar';
import { DefaultTheme, NavigationContainer, StackActions, createNavigationContainerRef } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import ConnectionBanner from './src/components/ConnectionBanner';
import MenuScreen from './src/screens/MenuScreen';
import SelectWaiterScreen from './src/screens/SelectWaiterScreen';
import ServerScreen from './src/screens/ServerScreen';
import TableDetailScreen from './src/screens/TableDetailScreen';
import TableMapScreen from './src/screens/TableMapScreen';
import { connect, onEvent } from './src/services/socket';
import { loadServer } from './src/services/server';
import { COLORS } from './src/utils/format';
import { notify } from './src/utils/notify';
import { loadWaiter } from './src/utils/waiter';

const Stack = createNativeStackNavigator();
const navigationRef = createNavigationContainerRef();

// Xử lý một chỗ để chỉ báo 1 lần dù nhiều màn của bàn đó đang mở
function closePaidTable({ type, data }) {
  if (type !== 'ORDER_PAID' || !navigationRef.isReady()) return;
  const isOpen = navigationRef
    .getRootState()
    .routes.some((r) => r.params?.orderId === data.id || r.params?.tableId === data.table.id);
  if (!isOpen) return;
  navigationRef.current.dispatch(StackActions.popTo('TableMap'));
  notify('Bàn đã thanh toán');
}
const theme = {
  ...DefaultTheme,
  colors: { ...DefaultTheme.colors, primary: COLORS.primary, background: COLORS.background },
};

export default function App() {
  const [initialRoute, setInitialRoute] = useState(null);

  // Đã chọn nhân viên từ trước thì vào thẳng sơ đồ bàn
  useEffect(() => {
    const unsubscribe = onEvent(closePaidTable);
    loadServer()
      .catch(() => {})
      .then(() => {
        connect();
        return loadWaiter();
      })
      .then((name) => setInitialRoute(name ? 'TableMap' : 'SelectWaiter'))
      .catch(() => setInitialRoute('SelectWaiter'));
    return unsubscribe;
  }, []);

  if (!initialRoute) return null;

  return (
    <SafeAreaProvider>
      <NavigationContainer ref={navigationRef} theme={theme}>
        <Stack.Navigator initialRouteName={initialRoute}>
          <Stack.Screen name="SelectWaiter" component={SelectWaiterScreen} options={{ title: 'Chọn nhân viên' }} />
          <Stack.Screen name="TableMap" component={TableMapScreen} options={{ title: 'Sơ đồ bàn' }} />
          <Stack.Screen
            name="Menu"
            component={MenuScreen}
            options={({ route }) => ({ title: `Chọn món – ${route.params.tableName}` })}
          />
          <Stack.Screen name="TableDetail" component={TableDetailScreen} options={{ title: 'Chi tiết bàn' }} />
          <Stack.Screen name="Server" component={ServerScreen} options={{ title: 'Server' }} />
        </Stack.Navigator>
      </NavigationContainer>
      <ConnectionBanner />
      <StatusBar style="dark" />
    </SafeAreaProvider>
  );
}
