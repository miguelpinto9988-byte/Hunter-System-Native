#!/usr/bin/env python3
"""Make a text EPUB from an explicitly licensed edition of a PDF.
Theses, tables and pagination remain available in the original PDF; entries
are indexed from EPUB XHTML on-device, not from the indexed PDF itself.
"""
from argparse import ArgumentParser
from html import escape
from pathlib import Path
import re
import subprocess
import zipfile

def convert(pdf:Path,out:Path,title:str,author:str,language:str,identifier:str,license_url:str,source:str):
    raw=subprocess.run(['pdftotext','-layout',str(pdf),'-'],capture_output=True,text=True,check=True).stdout
    raw=re.sub(r'[\x00-\x08\x0b\x0e-\x1f]','',raw)
    pages=raw.split('\f')
    if pages and not pages[-1].strip():pages.pop()
    if not pages or not any(p.strip() for p in pages):raise ValueError(f'No selectable text: {pdf}')
    out.parent.mkdir(parents=True,exist_ok=True)
    x=escape
    def xhtml(heading,html):
        return f'<?xml version="1.0" encoding="utf-8"?><html xmlns="http://www.w3.org/1999/xhtml" xml:lang="{x(language)}"><head><title>{x(heading)}</title></head><body>{html}</body></html>'
    with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
        z.writestr('mimetype','application/epub+zip',compress_type=zipfile.ZIP_STORED)
        z.writestr('META-INF/container.xml','<?xml version="1.0"?><container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container"><rootfiles><rootfile full-path="EPUB/package.opf" media-type="application/oebps-package+xml"/></rootfiles></container>')
        z.writestr('EPUB/credits.xhtml',xhtml(title,f'<h1>{x(title)}</h1><p>{x(author)}</p><p><a href="{x(source)}">Edición original</a> · <a href="{x(license_url)}">Licencia</a></p><p>Conversión a texto EPUB. El diseño y las imágenes del PDF pueden no aparecer. Consulte el original para las figuras y la maquetación de tablas.</p>'))
        links=[];manifest=['<item id="credits" href="credits.xhtml" media-type="application/xhtml+xml"/>','<item id="nav" properties="nav" href="nav.xhtml" media-type="application/xhtml+xml"/>'];spine=['<itemref idref="credits"/>']
        for i,pg in enumerate(pages,1):
            name=f'p{i:04d}';heading=f'Página {i}';html=f'<h1>{heading}</h1><pre style="white-space:pre-wrap">{x(pg.strip())}</pre>'
            z.writestr(f'EPUB/{name}.xhtml',xhtml(heading,html))
            links.append(f'<li><a href="{name}.xhtml">{heading}</a></li>')
            manifest.append(f'<item id="{name}" href="{name}.xhtml" media-type="application/xhtml+xml"/>')
            spine.append(f'<itemref idref="{name}"/>')
        z.writestr('EPUB/nav.xhtml',xhtml('Contenido','<nav xmlns:epub="http://www.idpf.org/2007/ops" epub:type="toc"><ol>'+''.join(links)+'</ol></nav>'))
        z.writestr('EPUB/package.opf',f'<?xml version="1.0"?><package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="id"><metadata xmlns:dc="http://purl.org/dc/elements/1.1/"><dc:identifier id="id">{x(identifier)}</dc:identifier><dc:title>{x(title)}</dc:title><dc:creator>{x(author)}</dc:creator><dc:language>{x(language)}</dc:language><dc:rights>{x(license_url)}</dc:rights><meta property="dcterms:modified">2026-12-13T00:00:00Z</meta></metadata><manifest>{"".join(manifest)}</manifest><spine>{"".join(spine)}</spine></package>')
    return len(pages)
if __name__=='__main__':
    p=ArgumentParser();p.add_argument('pdf',type=Path);p.add_argument('epub',type=Path)
    for key in ['title','author','language','identifier','license_url','source']:p.add_argument('--'+key.replace('_','-'),required=True)
    print(convert(**dict((k if k!='epub' else 'out',v) for k,v in vars(p.parse_args()).items())))
