import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useFavourites } from '../FavouritesContext';
import { colours } from '../theme';

/** Shows one event with its sessions and lets the user star it. */
export default function EventDetailsScreen({ route }) {
  const { event } = route.params;
  const { isFavourite, toggle } = useFavourites();
  const favourite = isFavourite(event.id);

  const fields = [
    ['Date', event.date],
    ['Location', event.location],
    ['Organiser', event.organiser],
    ['Type', event.type],
    ['Status', event.status],
    ['Email', event.email],
    ['Phone', event.phone],
  ];

  return (
    <ScrollView style={styles.screen} contentContainerStyle={styles.content}>
      <Text style={styles.title}>{event.name}</Text>
      <Pressable style={styles.button} onPress={() => toggle(event.id)}>
        <Text style={styles.buttonText}>{favourite ? '★ Favourite' : '☆ Favourite'}</Text>
      </Pressable>
      {fields.map(([label, value]) => (
        <Text key={label} style={styles.field}>{label}: {value}</Text>
      ))}
      {event.description ? <Text style={styles.description}>{event.description}</Text> : null}

      <Text style={styles.heading}>Sessions</Text>
      {event.sessions.length === 0 ? <Text style={styles.field}>No sessions yet.</Text> : null}
      {event.sessions.map((session) => (
        <View key={session.id} style={styles.session}>
          <Text style={styles.sessionName}>{session.name}</Text>
          <Text style={styles.field}>
            {session.time} · {session.room} · {session.speaker}
          </Text>
          <Text style={styles.sessionType}>{session.type}</Text>
        </View>
      ))}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colours.background },
  content: { padding: 16, gap: 6 },
  title: { fontSize: 22, fontWeight: 'bold', color: colours.text },
  button: {
    alignSelf: 'flex-start',
    backgroundColor: colours.primary,
    borderRadius: 8,
    paddingHorizontal: 16,
    paddingVertical: 10,
    marginVertical: 6,
  },
  buttonText: { color: '#fff', fontSize: 16, fontWeight: '600' },
  field: { fontSize: 15, color: colours.text },
  description: { fontSize: 15, color: colours.text, marginVertical: 8 },
  heading: { fontSize: 18, fontWeight: 'bold', marginTop: 12, color: colours.text },
  session: { marginTop: 8 },
  sessionName: { fontSize: 15, fontWeight: 'bold', color: colours.text },
  sessionType: { fontSize: 13, color: colours.muted },
});
