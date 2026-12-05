// Một kết nối STOMP cho cả App. App chỉ SUBSCRIBE, không gửi gì lên.
import { useEffect, useRef, useSyncExternalStore } from 'react';
import { Client } from '@stomp/stompjs';
import { isMock, wsUrl } from './server';

const eventListeners = new Set();
const statusListeners = new Set();
let client = null;
let connected = true; // chế độ mock coi như luôn kết nối

const emit = (event) => eventListeners.forEach((listener) => listener(event));
const setConnected = (value) => {
  connected = value;
  statusListeners.forEach((listener) => listener());
};

export function onEvent(listener) {
  eventListeners.add(listener);
  return () => eventListeners.delete(listener);
}

// Gọi lại khi đổi server
export function connect() {
  client?.deactivate();
  client = null;
  setConnected(true);
  if (isMock()) return;

  const next = new Client({
    brokerURL: wsUrl(),
    reconnectDelay: 3000,
    connectionTimeout: 5000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
    forceBinaryWSFrames: true, // bắt buộc trên React Native
    appendMissingNULLonIncoming: true, // bắt buộc trên React Native
    onConnect: () => {
      if (client !== next) return;
      setConnected(true);
      const receive = (message) => emit(JSON.parse(message.body));
      next.subscribe('/topic/tables', receive);
      next.subscribe('/topic/orders', receive);
      emit({ type: 'RECONNECTED' }); // tải lại để không sót sự kiện lúc mất mạng
    },
    onWebSocketClose: () => {
      if (client === next) setConnected(false);
    },
  });
  client = next;
  next.activate();
}

export function useServerEvent(handler) {
  const latest = useRef(handler);
  latest.current = handler;
  useEffect(() => onEvent((event) => latest.current(event)), []);
}

const subscribeStatus = (listener) => {
  statusListeners.add(listener);
  return () => statusListeners.delete(listener);
};
export const useConnected = () => useSyncExternalStore(subscribeStatus, () => connected);
