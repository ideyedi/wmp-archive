from ctypes import *
import time
libFilePath="/opt/wmp-tcryptokey-api/scp/libscpdb_agent.so"
iniFilePath="/opt/wmp-tcryptokey-api/scp/scpdb_agent.ini"
clib = cdll.LoadLibrary(libFilePath)

plain = create_string_buffer("123456-1234567")
enc   = create_string_buffer(128)
encLen = c_int()
dec   = create_string_buffer(128)
decLen = c_int()
outContextStr = create_string_buffer(2048)
outContextStrLen = c_int()

ret = clib.SCP_ExportContext( iniFilePath, "CUL_KEY1", outContextStr, byref(outContextStrLen), sizeof(outContextStr));
if  ret != 0:
	print 'clib.SCP_ExportContext => %d' % ret
	exit()


print 'Plain     (%d)        : %s' % (len(plain.value),repr(plain.value))

ret = clib.SCP_EncStr(iniFilePath, outContextStr, plain, len(plain.value), enc, byref(encLen), sizeof(enc) )
if  ret != 0:
	print 'clib.SCP_EncStr => %d' % ret
	exit()

print 'SCP_EncStr(%d)        : %s' % (encLen.value,repr(enc.value))

ret = clib.SCP_DecStr(iniFilePath, outContextStr, enc, len(enc.value), dec, byref(decLen), sizeof(dec) )
if  ret != 0:
	print 'clib.SCP_DecStr => %d' % ret
	exit()

print 'SCP_DecStr(%d)        : %s' % (decLen.value,repr(dec.value))

ret = clib.SCP_EncB64(iniFilePath, outContextStr, plain, len(plain.value), enc, byref(encLen), sizeof(enc) )
if  ret != 0:
	print 'clib.SCP_EncB64 => %d' % ret
	exit()

print 'SCP_EncB64(%d)        : %s' % (encLen.value,repr(enc.value))

ret = clib.SCP_DecB64(iniFilePath, outContextStr, enc, len(enc.value), dec, byref(decLen), sizeof(dec) )
if  ret != 0:
	print 'clib.SCP_DecB64 => %d' % ret
	exit()

print 'SCP_DecB64(%d)        : %s' % (decLen.value,repr(dec.value))

ret = clib.SCP_EncFile(iniFilePath, outContextStr, inFilePath, encFilePath );
if  ret != 0:
	print 'clib.SCP_EncFile => %d' % ret
	exit()

print 'SCP_EncFile ret (%d)' % (ret)

ret = clib.SCP_DecFile(iniFilePath, outContextStr, encFilePath, decFilePath );
if  ret != 0:
	print 'clib.SCP_DecFile => %d' % ret
	exit()

print 'SCP_DecFile ret (%d)' % (ret)

outKeyStr = create_string_buffer(256)
outKeyStrLen = c_int()

ret = clib.SCP_ExportKey( iniFilePath, "KEY2", " ", outKeyStr, byref(outKeyStrLen), sizeof(outKeyStr));
if  ret != 0:
	print 'clib.SCP_ExportKey => %d' % ret
	exit()

print 'SCP_ExportKey(%d)     : %s' % (outKeyStrLen.value, repr(outKeyStr.value))


time.sleep(2)
