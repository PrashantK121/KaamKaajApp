import { useState } from 'react';
import { FlatList, Pressable, StyleSheet, Text, TextInput, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import BigButton from '@/components/BigButton';
import type { RootStackParamList } from '@/navigation/RootNavigator';
import { theme } from '@/theme';

type Props = NativeStackScreenProps<RootStackParamList, 'ConsumerHome'>;

// TODO: load from GET /v1/categories (cache offline).
const CATEGORIES = [
  { id: 'electrician', icon: '💡', hi: 'Electrician' },
  { id: 'plumber', icon: '🚰', hi: 'Plumber' },
  { id: 'house-help', icon: '🧹', hi: 'Ghar ka kaam' },
  { id: 'delivery', icon: '📦', hi: 'Delivery' },
  { id: 'carpenter', icon: '🪚', hi: 'Carpenter' },
  { id: 'painter', icon: '🎨', hi: 'Painter' },
];

/** Manual search is the primary path; voice assistant is one tap away. */
export default function ConsumerHomeScreen({ navigation }: Props) {
  const { t } = useTranslation();
  const [q, setQ] = useState('');

  return (
    <View style={styles.container}>
      <TextInput
        style={styles.search}
        placeholder={t('search.placeholder')}
        value={q}
        onChangeText={setQ}
        onSubmitEditing={() => navigation.navigate('SearchResults', { q })}
        returnKeyType="search"
      />
      <BigButton icon="🎙️" label={t('voice.assistantTitle')} onPress={() => navigation.navigate('VoiceAssistant')} />
      <FlatList
        data={CATEGORIES}
        numColumns={3}
        keyExtractor={(c) => c.id}
        renderItem={({ item }) => (
          <Pressable style={styles.tile} onPress={() => navigation.navigate('SearchResults', { categoryId: item.id })}>
            <Text style={styles.tileIcon}>{item.icon}</Text>
            <Text style={styles.tileLabel}>{item.hi}</Text>
          </Pressable>
        )}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, padding: theme.spacing(2) },
  search: {
    minHeight: theme.touchTarget,
    borderWidth: 1,
    borderColor: theme.colors.muted,
    borderRadius: 12,
    paddingHorizontal: theme.spacing(2),
    fontSize: theme.font.body,
  },
  tile: {
    flex: 1,
    aspectRatio: 1,
    margin: theme.spacing(0.5),
    backgroundColor: theme.colors.surface,
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
  },
  tileIcon: { fontSize: 36 },
  tileLabel: { fontSize: 14, marginTop: 4, textAlign: 'center' },
});
