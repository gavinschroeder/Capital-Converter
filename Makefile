JAVAC = javac

all:
	$(JAVAC) server.java
	$(JAVAC) client.java

clean:
	rm -f *.class