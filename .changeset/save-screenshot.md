---
type: minor
---

`Stage.saveScreenshot(path)` saves the next frame drawn of the stage as a PNG, at the stage's size
and with everything the window shows of it, also while the window is covered or minimised.
`saveScreenshot(path, done)` runs `done` once the file is written, for a tour that saves a picture
of every screen. `-Dscratch4j.capture.after=<ticks>` takes the capture of each stage that many
ticks after it is first shown, for screens whose sprites fly in.
