import { ImageSourcePropType, StyleSheet } from 'react-native';
import { Image, ImageContentFit } from 'expo-image';

type Props = {
  imgSource: ImageSourcePropType;
  selectedImage?: string;
  contentFit?: ImageContentFit;
};

export default function ImageViewer({
  imgSource,
  selectedImage,
  contentFit = 'cover',
}: Props) {
  const imageSource = selectedImage ? { uri: selectedImage } : imgSource;

  return (
    <Image
      accessibilityLabel="Selected photo"
      contentFit={contentFit}
      source={imageSource}
      style={styles.image}
    />
  );
}

const styles = StyleSheet.create({
  image: {
    width: 320,
    height: 440,
    borderRadius: 18,
  },
});