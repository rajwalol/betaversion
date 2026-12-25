package org.jcodec.codecs.mpeg12.bitstream;
import java.nio.ByteBuffer;

public interface MPEGHeader {

    void write(ByteBuffer bb);

}
