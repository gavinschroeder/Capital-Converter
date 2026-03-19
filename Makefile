JAVAC = javac

all:
	$(JAVAC) server.java
	$(JAVAC) client.java

clean:
	rm -f *.class

dirs:
	mkdir -p server_files client_files