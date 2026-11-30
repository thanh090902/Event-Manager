import { NavigationContainer } from '@react-navigation/native';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { Text } from 'react-native';
import { StatusBar } from 'expo-status-bar';
import { FavouritesProvider } from './src/FavouritesContext';
import EventListScreen from './src/screens/EventListScreen';
import EventDetailsScreen from './src/screens/EventDetailsScreen';
import { colours } from './src/theme';

const Tab = createBottomTabNavigator();
const Stack = createNativeStackNavigator();

function FavouritesScreen(props) {
  return <EventListScreen {...props} favouritesOnly />;
}

function tabIcon(symbol) {
  return ({ color }) => <Text style={{ color, fontSize: 20 }}>{symbol}</Text>;
}

/** The two tabs: all events and the events starred on this phone. */
function Tabs() {
  return (
    <Tab.Navigator screenOptions={{ tabBarActiveTintColor: colours.primary }}>
      <Tab.Screen name="Events" component={EventListScreen} options={{ tabBarIcon: tabIcon('☰') }} />
      <Tab.Screen name="Favourites" component={FavouritesScreen} options={{ tabBarIcon: tabIcon('★') }} />
    </Tab.Navigator>
  );
}

export default function App() {
  return (
    <FavouritesProvider>
      <NavigationContainer>
        <Stack.Navigator>
          <Stack.Screen name="Home" component={Tabs} options={{ headerShown: false }} />
          <Stack.Screen name="Details" component={EventDetailsScreen} options={{ title: 'Event details' }} />
        </Stack.Navigator>
      </NavigationContainer>
      <StatusBar style="dark" />
    </FavouritesProvider>
  );
}
