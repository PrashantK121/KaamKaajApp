import { useEffect, useState } from 'react';
import { FlatList, Pressable, StyleSheet, Text, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import { coreApi } from '@/api/client';
import type { ProviderSummary } from '@/api/types';
import type { RootStackParamList } from '@/navigation/RootNavigator';
import { theme } from '@/theme';

type Props = NativeStackScreenProps<RootStackParamList, 'SearchResults'>;

export default function SearchResultsScreen({ navigation, route }: Props) {
  const { t } = useTranslation();
  const [items, setItems] = useState<ProviderSummary[]>([]);

  useEffect(() => {
    // TODO: real location from expo-location; filters (available now, rating).
    const params = new URLSearchParams({ lat: '25.4358', lng: '81.8463' });
    if (route.params.categoryId) params.set('categoryId', route.params.categoryId);
    if (route.params.q) params.set('q', route.params.q);
    coreApi<ProviderSummary[]>(`/v1/search/providers?${params}`).then(setItems).catch(() => setItems([]));
  }, [route.params]);

  return (
    <FlatList
      data={items}
      keyExtractor={(p) => p.id}
      contentContainerStyle={{ padding: theme.spacing(2) }}
      renderItem={({ item }) => (
        <Pressable style={styles.card} onPress={() => navigation.navigate('ProviderDetail', { providerId: item.id })}>
          <View style={styles.row}>
            <Text style={styles.name}>{item.name}</Text>
            {item.availableNow && <Text style={styles.badge}>{t('search.availableNow')}</Text>}
          </View>
          <Text>
            ⭐ {item.ratingAvg.toFixed(1)} ({item.ratingCount}) · {item.distanceKm.toFixed(1)} km
            {item.startingPriceInr ? ` · ₹${item.startingPriceInr}+` : ''}
          </Text>
          {!item.recentlyActive && <Text style={styles.muted}>{t('search.notRecentlyActive')}</Text>}
        </Pressable>
      )}
    />
  );
}

const styles = StyleSheet.create({
  card: { padding: theme.spacing(2), borderRadius: 12, backgroundColor: theme.colors.surface, marginBottom: theme.spacing(1) },
  row: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  name: { fontSize: theme.font.body, fontWeight: '700' },
  badge: { color: theme.colors.success, fontWeight: '700' },
  muted: { color: theme.colors.muted, marginTop: 4 },
});
