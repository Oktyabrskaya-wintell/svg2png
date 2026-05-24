package config;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

public class ConverterConfig {

    private String inputDirectory;
    private String outputDirectory;
    private boolean recursive;
    private double pngQuality;
    private float width = 0f;
    private float height = 0f;
    private float scale = 1.0f;

    public static ConverterConfig loadFromYaml() {
        Yaml yaml = new Yaml();
        InputStream inputStream = ConverterConfig.class.getClassLoader()
                .getResourceAsStream("application.yaml");

        if (inputStream == null) {
            System.out.println("未找到配置文件，使用默认配置");
            return new ConverterConfig();
        }

        try {
            Map<String, Object> config = yaml.load(inputStream);
            Map<String, Object> converter = (Map<String, Object>) config.get("svg");
            converter = (Map<String, Object>) converter.get("converter");

            ConverterConfig converterConfig = new ConverterConfig();
            converterConfig.setInputDirectory((String) converter.getOrDefault("input-directory", "./svgs"));
            converterConfig.setOutputDirectory((String) converter.get("output-directory"));
            converterConfig.setRecursive((Boolean) converter.getOrDefault("recursive", true));
            converterConfig.setPngQuality((Double) converter.getOrDefault("png-quality", 1.0));

            Object widthObj = converter.get("width");
            if (widthObj != null) {
                converterConfig.setWidth(((Number) widthObj).floatValue());
            }

            Object heightObj = converter.get("height");
            if (heightObj != null) {
                converterConfig.setHeight(((Number) heightObj).floatValue());
            }

            Object scaleObj = converter.get("scale");
            if (scaleObj != null) {
                converterConfig.setScale(((Number) scaleObj).floatValue());
            }

            System.out.println("已加载配置文件: application.yaml");
            return converterConfig;
        } catch (Exception e) {
            System.err.println("加载配置文件失败，使用默认配置: " + e.getMessage());
            return new ConverterConfig();
        }
    }

    public String getInputDirectory() {
        return inputDirectory;
    }

    public void setInputDirectory(String inputDirectory) {
        this.inputDirectory = inputDirectory;
    }

    public String getOutputDirectory() {
        return outputDirectory;
    }

    public void setOutputDirectory(String outputDirectory) {
        this.outputDirectory = outputDirectory;
    }

    public boolean isRecursive() {
        return recursive;
    }

    public void setRecursive(boolean recursive) {
        this.recursive = recursive;
    }

    public double getPngQuality() {
        return pngQuality;
    }

    public void setPngQuality(double pngQuality) {
        this.pngQuality = pngQuality;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

    @Override
    public String toString() {
        return "ConverterConfig{" +
                "inputDirectory='" + inputDirectory + '\'' +
                ", outputDirectory='" + outputDirectory + '\'' +
                ", recursive=" + recursive +
                ", pngQuality=" + pngQuality +
                ", width=" + width +
                ", height=" + height +
                ", scale=" + scale +
                '}';
    }
}
