package advanced.questions;

import advanced.customwritable.MinMaxWritable;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;
import org.apache.log4j.BasicConfigurator;

import java.io.IOException;

public class Questao6 {

    public static void main(String[] args) throws Exception {
        BasicConfigurator.configure();

        Configuration c = new Configuration();
        String[] files = new GenericOptionsParser(c, args).getRemainingArgs();

        Path input = new Path(files[0]);
        Path output = new Path(files[1]);

        Job j = new Job(c, "questao6");
        j.setJarByClass(Questao6.class);
        
        j.setMapperClass(Questao6Mapper.class);
        j.setCombinerClass(Questao6Combiner.class);
        j.setReducerClass(Questao6Reducer.class);
        
        j.setOutputKeyClass(Text.class);
        j.setOutputValueClass(MinMaxWritable.class);

        FileInputFormat.addInputPath(j, input);
        FileOutputFormat.setOutputPath(j, output);

        System.exit(j.waitForCompletion(true) ? 0 : 1);
    }

    public static class Questao6Mapper extends Mapper<LongWritable, Text, Text, MinMaxWritable> {
        private Text key = new Text("Brazil_2016");
        private MinMaxWritable minMax = new MinMaxWritable();

        public void map(LongWritable lineKey, Text value, Context context) 
                throws IOException, InterruptedException {
            String line = value.toString();
            
            // Skip header
            if (line.contains("Country")) {
                return;
            }

            String[] fields = line.split(";");
            
            // Check fields: Country(0), Year(1), Price(5)
            if (fields.length > 5) {
                String country = fields[0].trim();
                String yearStr = fields[1].trim();
                String priceStr = fields[5].trim();
                
                // Filter for Brazil and year 2016
                if (country.equalsIgnoreCase("Brazil") && yearStr.equals("2016")) {
                    if (!priceStr.isEmpty()) {
                        try {
                            long price = (long) Double.parseDouble(priceStr);
                            minMax.setMinPrice(price);
                            minMax.setMaxPrice(price);
                            context.write(key, minMax);
                        } catch (NumberFormatException e) {
                            // Skip records with invalid price data
                        }
                    }
                }
            }
        }
    }

    public static class Questao6Combiner extends Reducer<Text, MinMaxWritable, Text, MinMaxWritable> {
        private MinMaxWritable result = new MinMaxWritable();

        public void reduce(Text key, Iterable<MinMaxWritable> values, Context context) 
                throws IOException, InterruptedException {
            long minPrice = Long.MAX_VALUE;
            long maxPrice = Long.MIN_VALUE;
            
            for (MinMaxWritable val : values) {
                if (val.getMinPrice() < minPrice) {
                    minPrice = val.getMinPrice();
                }
                if (val.getMaxPrice() > maxPrice) {
                    maxPrice = val.getMaxPrice();
                }
            }
            
            result.setMinPrice(minPrice);
            result.setMaxPrice(maxPrice);
            context.write(key, result);
        }
    }

    public static class Questao6Reducer extends Reducer<Text, MinMaxWritable, Text, MinMaxWritable> {
        private MinMaxWritable result = new MinMaxWritable();

        public void reduce(Text key, Iterable<MinMaxWritable> values, Context context) 
                throws IOException, InterruptedException {
            long minPrice = Long.MAX_VALUE;
            long maxPrice = Long.MIN_VALUE;
            
            for (MinMaxWritable val : values) {
                if (val.getMinPrice() < minPrice) {
                    minPrice = val.getMinPrice();
                }
                if (val.getMaxPrice() > maxPrice) {
                    maxPrice = val.getMaxPrice();
                }
            }
            
            result.setMinPrice(minPrice);
            result.setMaxPrice(maxPrice);
            context.write(key, result);
        }
    }
}
