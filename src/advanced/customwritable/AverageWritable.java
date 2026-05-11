package advanced.customwritable;

import org.apache.hadoop.io.Writable;
import org.apache.hadoop.io.WritableComparable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Objects;

/**
 * Custom writable for storing sum and count to calculate average
 * Used in Questões 5 and 7
 */
public class AverageWritable implements WritableComparable<AverageWritable> {
    private long sum;
    private long count;

    public AverageWritable() {
        this.sum = 0;
        this.count = 0;
    }

    public AverageWritable(long sum, long count) {
        this.sum = sum;
        this.count = count;
    }

    public long getSum() {
        return sum;
    }

    public void setSum(long sum) {
        this.sum = sum;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public double getAverage() {
        return count == 0 ? 0 : (double) sum / count;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeLong(sum);
        out.writeLong(count);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        sum = in.readLong();
        count = in.readLong();
    }

    @Override
    public int compareTo(AverageWritable other) {
        if (this.sum < other.sum) {
            return -1;
        } else if (this.sum > other.sum) {
            return 1;
        }
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AverageWritable that = (AverageWritable) o;
        return sum == that.sum && count == that.count;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sum, count);
    }

    @Override
    public String toString() {
        return String.format("%.2f", getAverage());
    }
}
