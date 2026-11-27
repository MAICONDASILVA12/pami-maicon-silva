import { Modal, View, Text, Pressable, StyleSheet } from 'react-native';
import { PropsWithChildren } from 'react';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';

type Props = PropsWithChildren<{
  isVisible: boolean;
  onClose: () => void;
}>;

export default function EmojiPicker({ isVisible, children, onClose }: Props) {
  return (
    <Modal
      animationType="slide"
      transparent={true}
      visible={isVisible}
      onRequestClose={onClose}
    >
      <View style={styles.modalContent}>
        <View style={styles.titleContainer}>
          <Text style={styles.title}>Choose a sticker</Text>
          <Pressable
            accessibilityRole="button"
            accessibilityLabel="Close sticker picker"
            onPress={onClose}
            style={({ pressed }) => [styles.closeButton, pressed && styles.pressed]}
          >
            <MaterialIcons name="close" color="#cbd5e1" size={20} />
          </Pressable>
        </View>
        <View style={styles.bodyContainer}>{children}</View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  modalContent: {
    height: '28%',
    width: '100%',
    backgroundColor: '#1e293b',
    borderTopRightRadius: 22,
    borderTopLeftRadius: 22,
    borderTopWidth: 1,
    borderColor: '#334155',
    position: 'absolute',
    bottom: 0,
  },
  titleContainer: {
    height: 48,
    backgroundColor: '#172033',
    borderTopRightRadius: 22,
    borderTopLeftRadius: 22,
    paddingHorizontal: 20,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  title: {
    color: '#f8fafc',
    fontSize: 15,
    fontWeight: '600',
  },
  closeButton: {
    padding: 4,
    borderRadius: 8,
  },
  bodyContainer: {
    flex: 1,
    justifyContent: 'center',
  },
  pressed: {
    opacity: 0.7,
  },
});