# Suggested Manual Test Case Updates

Use these rows to improve the `Actual Result` column in your report for the image converter component.

| TC ID | Test Case Description | Actual Result | Status |
|---|---|---|---|
| TC-004 | Upload unsupported format (`.pdf`) via Select files | PDF upload changed the page state and showed the `Clear` button, but no preview, download button, or error message was shown. | Fail |
| TC-005 | Upload unsupported format (`.gif`) via Select files | GIF file was accepted on the `To PNG` converter, dimensions `1x1` were displayed, and a download button appeared although GIF is not listed as supported. | Fail |
| TC-006 | Upload file greater than `20 MB` | File upload changed the page state and showed `Clear`, but no preview, download button, or validation message was shown. | Fail |
| TC-007 | Upload file exactly `20 MB` | File upload changed the page state and showed `Clear`, but no preview, download button, or validation message was shown, so boundary handling is unclear. | Fail |
| TC-008 | Upload corrupted / zero-byte file | Zero-byte file changed the page state and showed `Clear`, but no preview, download button, or validation message was shown. | Fail |

## Strong automated test cases to mention in the viva

1. Upload valid `JPG` and verify `.png` output download.
2. Upload valid `PNG` and verify `.jpg` output download.
3. Upload valid `JPG` and verify `.webp` output download.
4. Upload invalid `PDF` and verify no downloadable result is generated.
5. Upload zero-byte file and verify no downloadable result is generated.
6. Show defect case where `GIF` is accepted unexpectedly.
