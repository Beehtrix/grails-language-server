package io.github.vdassios.grailsls.analysis;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import groovyjarjarasm.asm.ClassReader;
import groovyjarjarasm.asm.Opcodes;

/**
 * Which top-level classes of the jars and the JDK a file of another package may import: the public ones, by their class
 * files' access flags. Each class file is found through the module loader, as the compile finds it, and only its header
 * is read, with Groovy's ASM; once per package, on its first listing. A class file this Groovy's ASM cannot read, such
 * as a newer JDK's, is asked through its class, loaded but not initialized; a class neither way reads is public, so it
 * is still offered.
 */
final class PublicClasses {
  private final ClassLoader loader;
  /** Per package, its listed classes that are not public, qualified. */
  private final Map<String, Set<String>> hidden = new ConcurrentHashMap<>();

  PublicClasses(ClassLoader loader) {
    this.loader = loader;
  }

  /** The classes of a package, as the class path lists them ({@code packageName.Name}), that are public. */
  List<String> of(String packageName, List<String> classNames) {
    Set<String> notPublic = hidden.computeIfAbsent(packageName, p -> notPublic(classNames));
    return notPublic.isEmpty() ? classNames : classNames.stream().filter(name -> !notPublic.contains(name)).collect(Collectors.toList());
  }

  private Set<String> notPublic(List<String> classNames) {
    Set<String> found = new HashSet<>();
    for (String className : classNames) {
      if (!isPublic(className)) {
        found.add(className);
      }
    }
    return found;
  }

  private boolean isPublic(String className) {
    try (InputStream in = loader.getResourceAsStream(className.replace('.', '/') + ".class")) {
      if (in != null) {
        return (new ClassReader(in).getAccess() & Opcodes.ACC_PUBLIC) != 0;
      }
    } catch (IOException | RuntimeException e) {
      // a class file newer than this Groovy's ASM reads: its class says
    }
    try {
      return Modifier.isPublic(Class.forName(className, false, loader).getModifiers());
    } catch (ClassNotFoundException | LinkageError | SecurityException e) {
      return true;
    }
  }
}
