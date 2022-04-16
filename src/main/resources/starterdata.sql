--
-- platforms
--
INSERT INTO platforms (platform_id, name) VALUES (1, 'Twitter');
INSERT INTO platforms (platform_id, name) VALUES (2, 'LinkedIn');

--
-- media_types
--
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 1, 'audio/aac', 'AAC audio', 'aac');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 2, 'application/x-freearc', 'Archive document (multiple files embedded)', 'arc');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 3, 'image/avif', 'AVIF image', 'avif');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 4, 'video/x-msvideo', 'AVI: Audio Video Interleave', 'avi');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 5, 'application/vnd.amazon.ebook', 'Amazon Kindle eBook format', 'azw');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 6, 'application/octet-stream', 'Any kind of binary data', 'bin');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 7, 'image/bmp', 'Windows OS/2 Bitmap Graphics', 'bmp');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 8, 'application/x-bzip', 'BZip archive', 'bz');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES ( 9, 'application/x-bzip2', 'BZip2 archive', 'bz2');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (10, 'application/x-cdf', 'CD audio', 'cda');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (11, 'application/x-csh', 'C-Shell script', 'csh');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (12, 'text/css', 'Cascading Style Sheets (CSS)', 'css');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (13, 'text/csv', 'Comma-separated values (CSV)', 'csv');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (14, 'application/msword', 'Microsoft Word', 'doc');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (15, 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'Microsoft Word (OpenXML)', 'docx');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (16, 'application/vnd.ms-fontobject', 'MS Embedded OpenType fonts', 'eot');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (17, 'application/epub+zip', 'Electronic publication (EPUB)', 'epub');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (18, 'application/gzip', 'GZip Compressed Archive', 'gz');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (19, 'image/gif', 'Graphics Interchange Format (GIF)', 'gif');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (20, 'text/html', 'HyperText Markup Language (HTML)', 'htm');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (21, 'text/html', 'HyperText Markup Language (HTML)', 'html');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (22, 'image/vnd.microsoft.icon', 'Icon format', 'ico');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (23, 'text/calendar', 'iCalendar format', 'ics');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (24, 'application/java-archive', 'Java Archive (JAR)', 'jar');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (25, 'image/jpeg', 'JPEG images', 'jpg');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (26, 'image/jpeg', 'JPEG images', 'jpeg');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (27, 'text/javascript', 'JavaScript', 'js');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (28, 'application/json', 'JSON format', 'json');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (29, 'application/ld+json', 'JSON-LD format', 'jsonld');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (30, 'audio/midi', 'Musical Instrument Digital Interface (MIDI)', 'mid');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (31, 'audio/x-midi', 'Musical Instrument Digital Interface (MIDI)', 'mid');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (32, 'audio/midi', 'Musical Instrument Digital Interface (MIDI)', 'midi');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (33, 'audio/x-midi', 'Musical Instrument Digital Interface (MIDI)', 'midi');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (34, 'text/javascript', 'JavaScript module', 'mjs');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (35, 'audio/mpeg', 'MP3 audio', 'mp3');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (36, 'video/mp4', 'MP4 video', 'mp4');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (37, 'video/mpeg', 'MPEG Video', 'mpeg');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (38, 'application/vnd.oasis.opendocument.presentation', 'OpenDocument presentation document', 'odp');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (39, 'application/vnd.oasis.opendocument.spreadsheet', 'OpenDocument spreadsheet document', 'ods');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (40, 'application/vnd.oasis.opendocument.text', 'OpenDocument text document', 'odt');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (41, 'audio/ogg', 'OGG audio', 'oga');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (42, 'video/ogg', 'OGG video', 'ogv');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (43, 'application/ogg', 'OGG', 'ogx');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (44, 'audio/opus', 'Opus audio', 'opus');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (45, 'font/otf', 'OpenType font', 'otf');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (46, 'image/png', 'Portable Network Graphics', 'png');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (47, 'application/pdf', 'Adobe Portable Document Format (PDF)', 'pdf');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (48, 'application/x-httpd-php', 'Hypertext Preprocessor (Personal Home Page)', 'php');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (49, 'application/vnd.ms-powerpoint', 'Microsoft PowerPoint', 'ppt');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (50, 'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'Microsoft PowerPoint (OpenXML)', 'pptx');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (51, 'application/vnd.rar', 'RAR archive', 'rar');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (52, 'application/rtf', 'Rich Text Format (RTF)', 'rtf');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (53, 'application/x-sh', 'Bourne shell script', 'sh');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (54, 'image/svg+xml', 'Scalable Vector Graphics (SVG)', 'svg');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (55, 'application/x-shockwave-flash', 'Small web format (SWF) or Adobe Flash document', 'swf');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (56, 'application/x-tar', 'Tape Archive (TAR)', 'tar');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (57, 'image/tiff', 'Tagged Image File Format (TIFF)', 'tif');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (58, 'image/tiff', 'Tagged Image File Format (TIFF)', 'tiff');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (59, 'video/mp2t', 'MPEG transport stream', 'ts');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (60, 'font/ttf', 'TrueType Font', 'ttf');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (61, 'text/plain', 'Text, (generally ASCII or ISO 8859-n)', 'txt');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (62, 'application/vnd.visio', 'Microsoft Visio', 'vsd');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (63, 'audio/wav', 'Waveform Audio Format', 'wav');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (64, 'audio/webm', 'WEBM audio', 'weba');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (65, 'video/webm', 'WEBM video', 'webm');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (66, 'image/webp', 'WEBP image', 'webp');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (67, 'font/woff', 'Web Open Font Format (WOFF)', 'woff');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (68, 'font/woff2', 'Web Open Font Format (WOFF)', 'woff2');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (69, 'application/xhtml+xml', 'XHTML', 'xhtml');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (70, 'application/vnd.ms-excel', 'Microsoft Excel', 'xls');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (71, 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 'Microsoft Excel (OpenXML)', 'xlsx');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (72, 'application/xml', 'XML', 'xml');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (73, 'application/vnd.mozilla.xul+xml', 'XUL', 'xul');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (74, 'application/zip', 'ZIP archive', 'zip');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (75, 'audio/3gpp', '3GPP audio container', '3gp');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (76, 'video/3gpp', '3GPP video container', '3gp');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (77, 'audio/3gpp2', '3GPP2 audio container', '3g2');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (78, 'video/3gpp2', '3GPP2 video container', '3g2');
INSERT INTO media_types (media_type_id, mime_type, media_type, file_extension) VALUES (79, 'application/x-7z-compressed', '7-zip archive', '7z');

--
-- time_units
--
INSERT INTO time_units (unit_id, name) VALUES (1, 'Minutes');
INSERT INTO time_units (unit_id, name) VALUES (2, 'Hours');
INSERT INTO time_units (unit_id, name) VALUES (3, 'Days');
INSERT INTO time_units (unit_id, name) VALUES (4, 'Weeks');
INSERT INTO time_units (unit_id, name) VALUES (5, 'Months');


COMMIT;
