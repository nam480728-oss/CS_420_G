import AsyncStorage from '@react-native-async-storage/async-storage';

const KEY = 'waiterName';
export const loadWaiter = () => AsyncStorage.getItem(KEY);
export const saveWaiter = (name) => AsyncStorage.setItem(KEY, name);
