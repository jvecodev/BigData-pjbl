package advanced.questions;

import advanced.customwritable.AverageWritable;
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

public class Questao7 {

    public static void main(String[] args) throws Exception {
        BasicConfigurator.configure();

        Configuration c = new Configuration();
        String[] files = new GenericOptionsParser(c, args).getRemainingArgs();

        Path input = new Path(files[0]);
        Path output = new Path(files[1]);

        Job j = new Job(c, "questao7");
        j.setJarByClass(Questao7.class);
        
        j.setMapperClass(Questao7Mapper.class);
        j.setCombinerClass(Questao7Combiner.class);
        j.setReducerClass(Questao7Reducer.class);
        
        j.setOutputKeyClass(Text.class);
        j.setOutputValueClass(AverageWritable.class);

        FileInputFormat.addInputPath(j, input);
        FileOutputFormat.setOutputPath(j, output);

        System.exit(j.waitForCompletion(true) ? 0 : 1);
    }

    public static class Questao7Mapper extends Mapper<LongWritable, Text, Text, AverageWritable> {
        private Text year = new Text();
        private AverageWritable avgWritable = new AverageWritable();

        public void map(LongWritable key, Text value, Context context) 
                throws IOException, InterruptedException {
            String line = value.toString();
            
            // Skip header
            if (line.contains("Country")) {
                return;
            }

            String[] fields = line.split(";");
            
            // Check fields: Country(0), Year(1), Flow(4), Price(5)
            if (fields.length > 5) {
                String country = fields[0].trim();
                String yearStr = fields[1].trim();
                String flowStr = fields[4].trim();
                String priceStr = fields[5].trim();
                
                // Filter for Brazil, Export flow, and valid data
                if (country.equalsIgnoreCase("Brazil") && 
                    flowStr.equalsIgnoreCase("Export") && 
                    !yearStr.isEmpty() && !priceStr.isEmpty()) {
                    try {
                        long price = (long) Double.parseDouble(priceStr);
                        year.set(yearStr);
                        avgWritable.setSum(price);
                        avgWritable.setCount(1);
                        context.write(year, avgWritable);
                    } catch (NumberFormatException e) {
                        // Skip records with invalid price data
                    }
                }
            }
        }
    }

    public static class Questao7Combiner extends Reducer<Text, AverageWritable, Text, AverageWritable> {
        private AverageWritable result = new AverageWritable();

        public void reduce(Text key, Iterable<AverageWritable> values, Context context) 
                throws IOException, InterruptedException {
            long totalSum = 0;
            long totalCount = 0;
            
            for (AverageWritable val : values) {
                totalSum += val.getSum();
                totalCount += val.getCount();
            }
            
            result.setSum(totalSum);
            result.setCount(totalCount);
            context.write(key, result);
        }
    }

    public static class Questao7Reducer extends Reducer<Text, AverageWritable, Text, AverageWritable> {
        private AverageWritable result = new AverageWritable();

        public void reduce(Text key, Iterable<AverageWritable> values, Context context) 
                throws IOException, InterruptedException {
            long totalSum = 0;
            long totalCount = 0;
            
            for (AverageWritable val : values) {
                totalSum += val.getSum();
                totalCount += val.getCount();
            }
            
            result.setSum(totalSum);
            result.setCount(totalCount);
            context.write(key, result);
        }
    }
}
