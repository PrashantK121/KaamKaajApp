import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import LoginScreen from '@/screens/auth/LoginScreen';
import RoleSelectScreen from '@/screens/auth/RoleSelectScreen';
import ConsumerHomeScreen from '@/screens/consumer/ConsumerHomeScreen';
import SearchResultsScreen from '@/screens/consumer/SearchResultsScreen';
import ProviderDetailScreen from '@/screens/consumer/ProviderDetailScreen';
import VoiceAssistantScreen from '@/screens/consumer/VoiceAssistantScreen';
import VoiceOnboardingScreen from '@/screens/provider/VoiceOnboardingScreen';
import ProviderDashboardScreen from '@/screens/provider/ProviderDashboardScreen';
import SubscriptionScreen from '@/screens/provider/SubscriptionScreen';

export type RootStackParamList = {
  RoleSelect: undefined;
  Login: { role: 'consumer' | 'provider' };
  ConsumerHome: undefined;
  SearchResults: { categoryId?: string; q?: string };
  ProviderDetail: { providerId: string };
  VoiceAssistant: undefined;
  VoiceOnboarding: undefined;
  ProviderDashboard: undefined;
  Subscription: undefined;
};

const Stack = createNativeStackNavigator<RootStackParamList>();

export default function RootNavigator() {
  const { t } = useTranslation();
  return (
    <Stack.Navigator initialRouteName="RoleSelect">
      <Stack.Screen name="RoleSelect" component={RoleSelectScreen} options={{ headerShown: false }} />
      <Stack.Screen name="Login" component={LoginScreen} options={{ title: t('auth.title') }} />
      <Stack.Screen name="ConsumerHome" component={ConsumerHomeScreen} options={{ title: 'KaamKaaj' }} />
      <Stack.Screen name="SearchResults" component={SearchResultsScreen} options={{ title: t('search.results') }} />
      <Stack.Screen name="ProviderDetail" component={ProviderDetailScreen} options={{ title: '' }} />
      <Stack.Screen name="VoiceAssistant" component={VoiceAssistantScreen} options={{ title: t('voice.assistantTitle') }} />
      <Stack.Screen name="VoiceOnboarding" component={VoiceOnboardingScreen} options={{ title: t('onboarding.title') }} />
      <Stack.Screen name="ProviderDashboard" component={ProviderDashboardScreen} options={{ title: t('provider.dashboard') }} />
      <Stack.Screen name="Subscription" component={SubscriptionScreen} options={{ title: t('subscription.title') }} />
    </Stack.Navigator>
  );
}
