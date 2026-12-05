package org.openpatch.scratch.web;

import org.teavm.model.ClassHolder;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.model.ClassHolderTransformerContext;
import org.teavm.model.MethodDescriptor;
import org.teavm.model.emit.ProgramEmitter;
import org.teavm.runtime.fs.VirtualFileSystem;
import org.teavm.runtime.fs.VirtualFileSystemProvider;

/**
 * Gives TeaVM's first file access the page's file system, even when it happens before a Window
 * exists. Java NIO can retain the first provider it sees, so replacing it at window creation is
 * too late for games that load saved settings in main.
 */
public final class WebFileSystemTransformer implements ClassHolderTransformer {
  @Override
  public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
    if (cls.getName().equals(VirtualFileSystemProvider.class.getName())) {
      var factory = cls.getMethod(new MethodDescriptor("create", VirtualFileSystem.class));
      var program = ProgramEmitter.create(factory, context.getHierarchy());
      program.construct(WebFiles.class).cast(VirtualFileSystem.class).returnValue();
    }
  }
}
