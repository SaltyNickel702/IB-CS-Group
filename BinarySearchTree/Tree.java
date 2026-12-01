import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.io.IOException;

public class Tree {
	BinNode first;
	
	void add(BinNode node)
	{
		while (true)
		{
			
		}
	}

	Value request (int ID){
		return null;
	}

	void save (String rel) {

	}
	void load (String fileName) {
		try {
            String content = Files.readString(Path.of(fileName));
            System.out.println(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
}
