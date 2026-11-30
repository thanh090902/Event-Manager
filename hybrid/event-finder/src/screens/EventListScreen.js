import { useCallback, useState } from 'react';
import { FlatList, Pressable, RefreshControl, StyleSheet, Text, TextInput, View } from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import { loadEvents } from '../services/eventService';
import { filterEvents } from '../services/eventSearch';
import { useFavourites } from '../FavouritesContext';
import { colours } from '../theme';

/**
 * Shows events from the cloud with search by name and date. The Favourites tab reuses
 * this screen with favouritesOnly set to true.
 */
export default function EventListScreen({ navigation, favouritesOnly = false }) {
  const { isFavourite, toggle } = useFavourites();
  const [events, setEvents] = useState([]);
  const [cloudMessage, setCloudMessage] = useState('');
  const [name, setName] = useState('');
  const [date, setDate] = useState('');
  const [refreshing, setRefreshing] = useState(false);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    setLoading(true);
    const result = await loadEvents();
    setEvents(result.events);
    setCloudMessage(result.message);
    setLoading(false);
  }, []);

  // Reload every time the tab is opened, so new uploads from the admin app show up.
  useFocusEffect(
    useCallback(() => {
      refresh();
    }, [refresh]),
  );

  const onPullDown = async () => {
    setRefreshing(true);
    await refresh();
    setRefreshing(false);
  };

  const source = favouritesOnly ? events.filter((item) => isFavourite(item.id)) : events;
  const matches = filterEvents(source, name, date);
  let message = cloudMessage;
  if (!message && matches.length === 0) {
    if (loading) {
      message = 'Loading events…';
    } else {
      message = favouritesOnly ? 'No favourite events found.' : 'No events found.';
    }
  }

  return (
    <View style={styles.screen}>
      <TextInput
        style={styles.input}
        placeholder="Search by name"
        value={name}
        onChangeText={setName}
      />
      <TextInput
        style={styles.input}
        placeholder="Search by date (DD/MM/YYYY)"
        value={date}
        onChangeText={setDate}
      />
      {message ? <Text style={styles.message}>{message}</Text> : null}
      <FlatList
        data={matches}
        keyExtractor={(item) => String(item.id)}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onPullDown} />}
        renderItem={({ item }) => (
          <Pressable
            style={styles.row}
            onPress={() => navigation.navigate('Details', { event: item })}
          >
            <View style={styles.rowText}>
              <Text style={styles.name}>{item.name}</Text>
              <Text style={styles.summary}>{item.date} · {item.location}</Text>
              <Text style={styles.status}>{item.status}</Text>
            </View>
            <Pressable
              accessibilityLabel={isFavourite(item.id) ? 'Remove from favourites' : 'Add to favourites'}
              hitSlop={12}
              onPress={() => toggle(item.id)}
            >
              <Text style={styles.star}>{isFavourite(item.id) ? '★' : '☆'}</Text>
            </Pressable>
          </Pressable>
        )}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, paddingHorizontal: 16, paddingTop: 8, backgroundColor: colours.background },
  input: {
    borderWidth: 1,
    borderColor: colours.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 10,
    marginBottom: 8,
    fontSize: 16,
    backgroundColor: colours.surface,
  },
  message: { color: colours.warning, marginVertical: 8 },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 12,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colours.border,
  },
  rowText: { flex: 1 },
  name: { fontSize: 17, fontWeight: 'bold', color: colours.text },
  summary: { fontSize: 14, color: colours.text },
  status: { fontSize: 13, color: colours.muted },
  star: { fontSize: 28, color: colours.primary, paddingHorizontal: 8 },
});
