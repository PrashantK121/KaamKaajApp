import { Pressable, StyleSheet, Text } from 'react-native';
import { theme } from '@/theme';

type Props = { label: string; onPress: () => void; color?: string; icon?: string };

export default function BigButton({ label, onPress, color = theme.colors.primary, icon }: Props) {
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={label}
      onPress={onPress}
      style={({ pressed }) => [styles.btn, { backgroundColor: color, opacity: pressed ? 0.8 : 1 }]}
    >
      <Text style={styles.label}>
        {icon ? `${icon}  ` : ''}
        {label}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  btn: {
    minHeight: theme.touchTarget,
    borderRadius: 12,
    paddingHorizontal: theme.spacing(2),
    justifyContent: 'center',
    alignItems: 'center',
    marginVertical: theme.spacing(1),
  },
  label: { color: theme.colors.primaryText, fontSize: theme.font.body, fontWeight: '700' },
});
