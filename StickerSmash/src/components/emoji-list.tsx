import { useState } from 'react';
import {
  FlatList,
  ImageSourcePropType,
  Platform,
  Pressable,
  StyleSheet,
} from 'react-native';
import { Image } from 'expo-image';

type Props = {
  onSelect: (image: ImageSourcePropType) => void;
  onCloseModal: () => void;
};

export default function EmojiList({ onSelect, onCloseModal }: Props) {
  const [emoji] = useState<ImageSourcePropType[]>([
    require('@/assets/images/emoji1.png'),
    require('@/assets/images/emoji2.png'),
    require('@/assets/images/emoji3.png'),
    require('@/assets/images/emoji4.png'),
    require('@/assets/images/emoji5.png'),
    require('@/assets/images/emoji6.png'),
  ]);

  return (
    <FlatList
      horizontal
      data={emoji}
      keyExtractor={(_, index) => String(index)}
      showsHorizontalScrollIndicator={Platform.OS === 'web'}
      contentContainerStyle={styles.listContainer}
      renderItem={({ item }) => (
        <Pressable
          accessibilityRole="button"
          onPress={() => {
            onSelect(item);
            onCloseModal();
          }}
          style={({ pressed }) => [styles.itemWrapper, pressed && styles.pressed]}
        >
          <Image source={item} style={styles.image} />
        </Pressable>
      )}
    />
  );
}

const styles = StyleSheet.create({
  listContainer: {
    paddingHorizontal: 18,
    alignItems: 'center',
    gap: 12,
  },
  itemWrapper: {
    backgroundColor: '#0f172a',
    borderRadius: 16,
    padding: 10,
    borderWidth: 1,
    borderColor: '#334155',
  },
  image: {
    width: 76,
    height: 76,
  },
  pressed: {
    opacity: 0.75,
  },
});