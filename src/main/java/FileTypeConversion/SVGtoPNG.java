package FileTypeConversion;

import config.ConverterConfig;
import org.apache.batik.transcoder.TranscoderException;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.apache.batik.transcoder.TranscodingHints;
import org.apache.batik.anim.dom.SAXSVGDocumentFactory;
import org.apache.batik.util.XMLResourceDescriptor;
import org.apache.batik.anim.dom.SVGDOMImplementation;
import org.w3c.dom.Document;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class SVGtoPNG {

    private static final String SVG_EXTENSION = ".svg";
    private static final String PNG_EXTENSION = ".png";
    private static ConverterConfig config;

    public static void main(String[] args){
        String inputDir;
        String outputDir;

        if (args.length >= 1) {
            inputDir = args[0];
            outputDir = args.length > 1 ? args[1] : null;
            config = new ConverterConfig();
            System.out.println("使用命令行参数配置");
        } else {
            config = ConverterConfig.loadFromYaml();
            inputDir = config.getInputDirectory();
            outputDir = config.getOutputDirectory();
            System.out.println("配置信息: " + config);
        }

        if (outputDir == null || outputDir.isEmpty()) {
            outputDir = inputDir;
        }

        try {
            int convertedCount = convertDirectory(inputDir, outputDir);
            System.out.println("\n转换完成！共转换 " + convertedCount + " 个文件。");
        } catch (IOException e) {
            System.err.println("错误: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static int convertDirectory(String inputDirPath, String outputDirPath) throws IOException {
        Path inputDir = Paths.get(inputDirPath);
        Path outputDir = Paths.get(outputDirPath);

        if (!Files.exists(inputDir)) {
            throw new IOException("输入目录不存在: " + inputDirPath);
        }

        if (!Files.isDirectory(inputDir)) {
            throw new IOException("输入路径不是目录: " + inputDirPath);
        }

        Files.createDirectories(outputDir);

        int count = 0;
        try (Stream<Path> paths = Files.walk(inputDir)) {
            for (Path svgFile : paths.filter(p -> p.toString().toLowerCase().endsWith(SVG_EXTENSION)).toArray(Path[]::new)) {
                try {
                    Path relativePath = inputDir.relativize(svgFile);
                    Path pngFile = outputDir.resolve(relativePath.toString()
                            .substring(0, relativePath.toString().length() - SVG_EXTENSION.length())
                            + PNG_EXTENSION);

                    Files.createDirectories(pngFile.getParent());

                    System.out.println("转换: " + svgFile + " -> " + pngFile);
                    convertSvgToPng(svgFile.toFile(), pngFile.toFile());
                    count++;
                } catch (Exception e) {
                    System.err.println("转换失败: " + svgFile);
                    System.err.println("错误信息: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }

        return count;
    }

    public static void convertSvgToPng(File svgFile, File pngFile) throws IOException, TranscoderException {
        try (InputStream inputStream = new FileInputStream(svgFile);
             OutputStream outputStream = new FileOutputStream(pngFile)) {

            String parser = XMLResourceDescriptor.getXMLParserClassName();
            SAXSVGDocumentFactory factory = new SAXSVGDocumentFactory(parser);
            Document document = factory.createDocument(svgFile.toURI().toString(), inputStream);

            TranscoderInput input = new TranscoderInput(document);
            TranscoderOutput output = new TranscoderOutput(outputStream);

            PNGTranscoder transcoder = new PNGTranscoder();

            TranscodingHints hints = new TranscodingHints();
            hints.put(PNGTranscoder.KEY_DOM_IMPLEMENTATION, SVGDOMImplementation.getDOMImplementation());

            if (config != null) {
                float width = config.getWidth();
                float height = config.getHeight();
                float scale = config.getScale();

                if (width > 0 && height > 0) {
                    hints.put(PNGTranscoder.KEY_WIDTH, width);
                    hints.put(PNGTranscoder.KEY_HEIGHT, height);
                    System.out.println("  设置输出尺寸: " + width + "x" + height);
                } else if (scale > 0 && scale != 1.0f) {
                    System.out.println("  应用缩放比例: " + scale + "x");
                }
            }

            transcoder.setTranscodingHints(hints);

            transcoder.transcode(input, output);

            outputStream.flush();
        }
    }

}
